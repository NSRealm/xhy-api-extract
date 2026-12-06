# `POST /admin/form/updateSingleFieldAns` — 修改单个表单字段答案

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `178af89bdfec4dbf` |
| 声明路径模板 | `/admin/form/updateSingleFieldAns` |
| 解析后路径 | `/admin/form/updateSingleFieldAns` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminFormController#updateSingleFieldAns(com.shy.common.dto.SingleFieldAnswer,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminFormController.java#L353-L362` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：60） |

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
| 90 | `other` | `aop.log-info-init` | 在匹配控制器方法执行前将客户端 IP（IpUtil.getClientIp()）写入 SLF4J MDC 的 ip 键，方法结束（含异常）后清空整个线程 MDC；不拦截请求，不修改请求或响应。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 95 | `other` | `mybatis.datasource-rw-routing` | 在 xhy-api、xhy-super-admin、xhy-open-api 调用 com.shy..*.service.* 公有方法时，按 @DataSource 注解与方法名前缀自动将当前线程数据库查询路由到主库（WRITE）或只读从库（READ），调用结束或抛异常时清理 ThreadLocal；读接口若命中从库可能存在主从复制延迟。 |
| 100 | `idempotent` | `aop.idempotent` | 执行期间通过 Redis SETNX 实现并发互斥；抢锁失败立即拒绝，方法执行完毕（无论正常返回还是抛出异常）在 finally 中立即删除 Redis 锁键，不做完成后冷却窗口。 |
| 110 | `audit` | `aop.op-log` | 在目标方法执行前对比并记录会员/用户/单位/表单字段的修改明细到 zp_user_modify_log 与 zp_user_log_detail，并为被切方法开启数据库事务；对表单单字段更新分支同步校验非管理员修改联系人权限，不满足则阻断请求。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `body` | `fieldAnswer` | `com.shy.common.dto.SingleFieldAnswer` | 是 | - |  |

#### 请求对象展开：`fieldAnswer` (`com.shy.common.dto.SingleFieldAnswer`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `fieldId` | `java.lang.Long` | 是 | NotNull |  |
| `recordId` | `java.lang.Long` | 否 | - |  |
| `answerId` | `java.lang.Long` | 否 | - | 4.5 |
| `answers` | `java.util.List<com.shy.common.bo.FormAnswerItem>` | 是 | NotNull |  |
| `answers[].recordId` | `java.lang.Long` | 否 | - |  |
| `answers[].answer` | `java.lang.String` | 否 | - | 答案label |
| `answers[].bizValue` | `java.lang.String` | 否 | - | 答案value/选项id |
| `answers[].otherOption` | `java.lang.String` | 否 | - | 其他，可以填写 |
| `answers[].selectNum` | `java.lang.Integer` | 否 | - | 选项数量 |
| `processType` | `java.lang.Integer` | 否 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（10 处） |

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
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByPrimaryKeyWithTenant(fieldId,shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L337` |
| `write` (UPDATE) | `<unknown>` | L4743 if (!StaticFieldPool.bizFields().contains(field.getFieldProperty())) | `answerMapper.updateSingleColumnById(field.getShId(),staticField,fieldAnswer.getRecordId(),answer)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4744` / XML `xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L34-36` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByPrimaryKey(fieldId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3470` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3480` |
| `read` (SELECT) | `xhy_form_answer` | L4079 if (fieldAnswer.getAnswerId() != null) | `answerMapper.selectByPrimaryKeyWithTenant(fieldAnswer.getAnswerId(),field.getShId())` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4081` |
| `write` (DML) | `xhy_form_answer` | 无条件 | `answerMapper.updateByPrimaryKeySelective(answer)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4134` |
| `read` (SELECT) | `xhy_form_answer` | L4079 else !(fieldAnswer.getAnswerId() != null) | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1271` |
| `read` (SELECT) | `xhy_form_answer` | 无条件 | `answerMapper.selectByPrimaryKeyWithTenant(fieldAnswer.getAnswerId(),field.getShId())` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4773` |
| `write` (DML) | `xhy_form_answer` | 无条件 | `answerMapper.updateByPrimaryKeySelective(answer)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4785` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5111` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5120` |
| `read` (SELECT) | `xhy_form_answer` | 无条件 | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6704` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(fieldId == null \|\| fieldMapper.selectByPrimaryKeyWithTenant(fieldId,shId) == null,"未找到字段信息！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L337` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(field == null,"字段不存在")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4717` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L4718 if (outerModify && (bizFields().contains(field.getFieldProperty()) \|\| checkFields().contains(field.getFi...) | `new ValidateException("调用错误！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4720` |
| `com.shy.common.exception.BizException` | `-` | L4722 if (isUserEdit && !field.getEditable()) | `new BizException("该字段无法修改！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4723` |
| `com.shy.common.exception.BizException` | `-` | L4725 if (isUserEdit && StaticFieldPool.userEditForbidden(field.getFieldProperty())) | `new BizException("信息无法修改！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4726` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L4082 if (answer == null) | `new ValidateException("未找到表单答案！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4083` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L4095 if (answerList.isEmpty()) | `new ValidateException("未找到表单答案！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4096` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L4104 if (pageAnswers.size() != 1) | `new ValidateException("修改失败！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4105` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L4109 if (answer == null) | `new ValidateException("参数错误，未找到表单答案！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4110` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `new ValidateException("保存失败，计算得分异常！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4124` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1294 if (diff < 0) | `AssertUtils.error(count == null \|\| Integer.parseInt(count.toString()) + diff < 0,"选项：" + formOption.getT() + "，数量已满！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L4774 if (answer == null) | `new ValidateException("未找到表单答案！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4775` |
| `com.shy.common.exception.BizException` | `-` | L178 if (parser.pos != s.length()) | `new BizException("统计计算公式解析异常：存在多余字符")` | `xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L179` |
| `com.shy.common.exception.BizException` | `-` | L309 if (pos >= s.length() \|\| s.charAt(pos) != ')') | `new BizException("统计计算公式：括号未闭合")` | `xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L310` |
| `com.shy.common.exception.BizException` | `-` | - | `new BizException("统计计算公式：无法解析的因子")` | `xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L318` |
| `com.shy.common.exception.BizException` | `-` | L325 if (pos >= s.length() \|\| !Character.isDigit(s.charAt(pos))) | `new BizException("统计计算公式：数字格式错误")` | `xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L326` |
| `com.shy.common.exception.BizException` | `-` | L332 if (pos >= s.length() \|\| !Character.isDigit(s.charAt(pos))) | `new BizException("统计计算公式：数字格式错误")` | `xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L333` |
| `com.shy.common.exception.BizException` | `-` | L315 if (pos < s.length() && (Character.isDigit(s.charAt(pos)) \|\| s.charAt(pos) == '.')) | `new BizException("统计计算公式：数字格式错误")` | `xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L347` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4074`)
- **事件 / Redis / MQ 交互**：`publishEvent` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4136`); `get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295`); `incr` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L209`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211`); `get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`)

**静态分析诊断与截断提示**：

- `[WARNING] SQL_WRITE_TARGET_UNRESOLVED`：SET 的目标列无法全部绑定到具体表。
- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/60 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminFormController#updateSingleFieldAns(com.shy.common.dto.SingleFieldAnswer,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminFormController.java#L353-L362`
- `[L1 service]` `com.shy.db.service.impl.FormServiceImpl#assertFieldTenant(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L335-L338`
- `[L1 service]` `com.shy.db.service.impl.FormServiceImpl#updateSingleFieldAns(com.shy.common.dto.SingleFieldAnswer,boolean,boolean,java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4714-L4746`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#getFieldById(java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3468-L3471`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#getFieldById(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3473-L3481`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#upsertSingleFieldAnswer(com.shy.db.entity.XhyFormField,com.shy.common.dto.SingleFieldAnswer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4073-L4137`
- `[L3 other]` `com.shy.common.util.FormAnswerUtils#normalizePresentAnswers(java.util.List,java.lang.String,com.shy.common.entity.FormParamLimit)` → `xhy-common/src/main/java/com/shy/common/util/FormAnswerUtils.java#L75-L88`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getAnsByRecordId(java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1267-L1272`（条件：`L4079 else !(fieldAnswer.getAnswerId() != null)`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getRootField(java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2659-L2669`（条件：`L4091 if (answerList.isEmpty())`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#dealOptionCounter(com.shy.db.entity.XhyFormField,java.util.List,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1282-L1309`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#dealAnswerScore(com.shy.db.entity.XhyFormAnswer,java.util.List,java.util.List,com.shy.db.entity.XhyFormField)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4279-L4305`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#updateStatAns(com.shy.db.entity.XhyFormField,com.shy.common.dto.SingleFieldAnswer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4757-L4786`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#dealJump(com.shy.db.entity.XhyFormField,java.util.List,com.shy.db.entity.XhyFormAnswer,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4139-L4157`
- `[L4 other]` `com.shy.common.util.FormDateUtils#normalizePresentAnswer(java.lang.String,java.lang.String,com.shy.common.entity.FormParamLimit)` → `xhy-common/src/main/java/com/shy/common/util/FormDateUtils.java#L62-L71`（条件：`L84 if (item != null)`）
- `[L4 other]` `com.shy.common.util.RedisUtil#get(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146`（条件：`L1294 if (diff < 0)`）
- `[L4 other]` `com.shy.common.util.RedisUtil#incr(java.lang.String,long)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L200-L213`（条件：`L1304 if (diff != 0)`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#recalcStatisticsFields(java.util.List,java.util.List,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4808-L4821`
- `[L4 other]` `com.shy.common.itfc.BizFormDtoToFieldAnswer#assembleAnswerMap()` → `xhy-common/src/main/java/com/shy/common/itfc/BizFormDtoToFieldAnswer.java#L48-L142`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getSelectedOptionIds(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4159-L4171`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#clearJumpAnswers(com.shy.db.entity.XhyFormField,java.util.Set,com.shy.db.entity.XhyFormAnswer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4173-L4212`（条件：`L4153 if (!removedOptions.isEmpty())`）
- `[L5 other]` `com.shy.common.util.FormDateUtils#presentValue(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/FormDateUtils.java#L34-L45`（条件：`L84 if (item != null)`）
- `[L5 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L75-L79`
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#mergeFieldDefsIntoAnswers(java.util.List,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4788-L4806`
