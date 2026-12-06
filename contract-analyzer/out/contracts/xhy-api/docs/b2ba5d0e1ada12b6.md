# `POST /minaAdmin/user_apply_config/addApplyType` — 增加入会申请类型

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `b2ba5d0e1ada12b6` |
| 声明路径模板 | `/minaAdmin/user_apply_config/addApplyType` |
| 解析后路径 | `/minaAdmin/user_apply_config/addApplyType` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.minaAdmin.controller.MinaAdminMemberApplyConfigController#addApplyType(com.shy.db.entity.XhyMemberApplyType)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminMemberApplyConfigController.java#L118-L123` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：28） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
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
| `body` | `applyType` | `com.shy.db.entity.XhyMemberApplyType` | 是 | - |  |

#### 请求对象展开：`applyType` (`com.shy.db.entity.XhyMemberApplyType`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `id` | `java.lang.Integer` | 是 | NotNull |  |
| `shId` | `java.lang.Integer` | 否 | - |  |
| `memberType` | `java.lang.Integer` | 是 | NotNull | 会员类型 1 个人 2 单位 |
| `formId` | `java.lang.Long` | 否 | - | 表单id |
| `typeName` | `java.lang.String` | 是 | NotBlank | 类型名称 |
| `practitionerType` | `java.lang.Long` | 是 | NotNull | 从业类型id |
| `enable` | `java.lang.Boolean` | 是 | NotNull | 是否启用 |
| `createTime` | `java.util.Date` | 否 | - |  |
| `updateTime` | `java.util.Date` | 否 | - |  |
| `deleted` | `java.lang.Boolean` | 否 | - |  |
| `sortOrder` | `java.lang.Integer` | 否 | - | 排序号 |
| `docTemplate` | `java.lang.String` | 否 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（7 处） |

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

*(当前为静态确定性行为骨架；可通过 `prepare_llm_slices.py` + `wf_narrate_behaviors.py` 补充自然语言条件行为说明)*

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `xhy_member_apply_type` | 无条件 | `memberApplyTypeMapper.insertSelective(applyType)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L221` |
| `read` (SELECT) | `xhy_member_apply_type` | 无条件 | `memberApplyTypeMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L284` |
| `read` (SELECT) | `xhy_member_apply_type` | 无条件 | `memberApplyTypeMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L252` |
| `read` (SELECT) | `xhy_member_apply_type` | 无条件 | `memberApplyTypeMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L306` |
| `read` (SELECT) | `xhy_actor_type` | 无条件 | `configMapper.getTypeInfo(practitionerType)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L98` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102` |
| `read` (SELECT) | `xhy_practitioner_type_config` | 无条件 | `configMapper.getTypeInfo(practitionerType)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L98` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102` |
| `read` (SELECT) | `zp_cert` | 无条件 | `configMapper.getTypeInfo(practitionerType)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L98` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102` |
| `read` (SELECT) | `xhy_form` | 无条件 | `formMapper.selectByPrimaryKey(formId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L326` |
| `write` (DML) | `xhy_form` | 无条件 | `formMapper.insertSelective(form)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L166` |
| `read` (SELECT) | `xhy_form_page` | 无条件 | `pageMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L995` |
| `write` (DML) | `xhy_form_page` | L214 if (!pageList.isEmpty()) | `pageMapper.batchInsertSelectiveWithoutGeneratedKeys(pageList)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L215` |
| `write` (DML) | `xhy_form_field` | L207 if (!fieldList.isEmpty()) | `fieldMapper.batchInsertSelectiveWithoutGeneratedKeys(fieldList)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L208` |
| `read` (SELECT) | `xhy_actor_type` | L94 if (shId != null) | `actorTypeMapper.selectByPrimaryKeyWithTenant(typeId,shId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeServiceImpl.java#L87` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L285 if (exist != null) | `new ValidateException("请勿重复添加申请类型！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L286` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(applyType == null \|\| applyType.getFormId() == 0,"未找到对应会员类型的申请表单！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L307` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formId == null \|\| formId <= 0,"未找到表单信息！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L366` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(form == null,"未找到表单信息！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L368` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L94 if (shId != null) | `AssertUtils.error(typeId == null,"类型 id 不能为空！")` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L315` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L94 if (shId != null) | `AssertUtils.error(shId == null,"协会 id 不能为空！")` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L316` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L94 if (shId != null) | `AssertUtils.error(dbType == null,"类型不存在！")` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L319` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |

- **事件 / Redis / MQ 交互**：`get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/28 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.minaAdmin.controller.MinaAdminMemberApplyConfigController#addApplyType(com.shy.db.entity.XhyMemberApplyType)` → `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminMemberApplyConfigController.java#L118-L123`
- `[L1 service]` `com.shy.db.service.impl.UserApplyConfigServiceImpl#addApplyType(com.shy.db.entity.XhyMemberApplyType)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L213-L222`
- `[L2 service]` `com.shy.db.service.impl.UserApplyConfigServiceImpl#checkPractitionerType(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L277-L288`
- `[L2 service]` `com.shy.db.service.impl.UserApplyConfigServiceImpl#createPractitionerApplyForm(java.lang.Integer,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L290-L298`
- `[L2 service]` `com.shy.db.service.impl.UserApplyConfigServiceImpl#getNextSortOrder(java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L245-L257`
- `[L3 service]` `com.shy.db.service.impl.UserApplyConfigServiceImpl#getMemberApplyFormId(java.lang.Integer,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L300-L309`
- `[L3 service]` `com.shy.db.service.impl.PractitionerTypeServiceImpl#getTypeInfo(java.lang.Long)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L84-L87`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#copyForm(java.lang.Long,java.lang.String,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L360-L363`
- `[L4 service]` `com.shy.db.service.impl.PractitionerTypeServiceImpl#getTypeInfo(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L89-L99`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#doCopyForm(java.lang.Long,java.lang.String,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L365-L403`
- `[L5 service]` `com.shy.db.service.impl.PractitionerTypeServiceImpl#loadActorType(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L310-L321`（条件：`L94 if (shId != null)`）
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#getForm(java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L324-L327`
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#createForm(java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L163-L168`
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#getPageList(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L989-L996`
- `[L5 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#batchInsertPage(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L212-L217`
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230`
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#resetFields(java.lang.Long,java.util.Map,java.util.List,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L405-L437`
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#batchInsertField(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L205-L210`
- `[L6 service]` `com.shy.db.service.impl.ActorTypeServiceImpl#getById(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeServiceImpl.java#L82-L90`（条件：`L94 if (shId != null)`）
- `[L6 service]` `com.shy.db.service.impl.FormServiceImpl#buildForm(java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L177-L187`
- `[L6 other]` `com.shy.common.util.SequenceUtils#getNowTime()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171`
- `[L6 other]` `com.shy.common.util.SequenceUtils#getNextMill()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167`（条件：`L110 if (sequence == 0L)`）
- `[L6 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L75-L79`
