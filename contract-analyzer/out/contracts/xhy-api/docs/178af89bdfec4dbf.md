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
| `binding` | 200 | `443` | `application/json` | `json` | 参数绑定或 @Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端表单配置接口，修改单个表单字段答案。要求管理端登录（/admin 主体校验 + Bearer 会话），并有 @Idempotent 幂等锁与 @OpLogAnnotation 操作日志；控制器按 fieldId+租户校验字段后，以固定参数 isUserEdit=false、outerModify=true 调用服务：在 @Transactional 内定位校验答案、处理选项计数（Redis）、得分、统计与跳题后回写 xhy_form_answer，并发布 MemberModifyEvent、按静态字段映射动态更新业务实体表。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 管理端入口：@Idempotent 防重、@OpLogAnnotation(UPDATE_MEMBER_FIELD) 记录操作日志，@RequestShId 注入 shId，@RequestBody @Validated 绑定 SingleFieldAnswer，调用 assertFieldTenant 校验字段归属。 | /admin/form/updateSingleFieldAns, formService.assertFieldTenant | 校验通过后进入答案更新；成功返回 ResponseUtil.ok()（HTTP 200、业务码 0，data 为空）。 | `xhy-api/src/main/java/com/shy/admin/controller/AdminFormController.java#L353-L362` |
| 2 | 无条件（前置校验通过后执行） | 执行 fieldMapper.selectByPrimaryKeyWithTenant(fieldId,shId) 查询 xhy_form_field，fieldId 为空或字段不属于当前租户即抛 ValidateException「未找到字段信息！」。 | xhy_form_field, fieldMapper.selectByPrimaryKeyWithTenant | 不满足返回 HTTP 200、业务码 447；满足则继续。 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L335-L338` |
| 3 | 无条件（前置校验通过后执行） | 服务内以 getFieldById(fieldId,shId) → fieldMapper.selectByExampleLimitOne(example) 再取字段，为空抛「字段不存在」；outerModify=true 时若字段属业务/校验静态字段池则抛「调用错误！」。 | xhy_form_field, fieldMapper.selectByExampleLimitOne | 字段存在且不属于业务/校验字段池才继续；否则返回 HTTP 200、业务码 447。 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4716-L4720`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3473-L3481` |
| 4 | 仅在 L4079 if (fieldAnswer.getAnswerId() != null) 成立时触发 | 进入 @Transactional 的 upsertSingleFieldAnswer，先用 FormAnswerUtils.normalizePresentAnswers 归一日期「至今」答案，再执行 answerMapper.selectByPrimaryKeyWithTenant(fieldAnswer.getAnswerId(),field.getShId()) 取答案。 | xhy_form_answer, answerMapper.selectByPrimaryKeyWithTenant | 答案为空抛 HTTP 200、业务码 447（未找到表单答案！）；否则进入后续处理。 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4079-L4084` |
| 5 | 仅在 L4079 else !(fieldAnswer.getAnswerId() != null) 成立时触发 | answerId 为空时按 formId+recordId 查答案（getAnsByRecordId → answerMapper.selectByExample(example)），为空则用 getRootField 回退引用字段再查；按页过滤后答案数≠1 抛「修改失败！」。 | xhy_form_answer, getAnsByRecordId | 找不到唯一答案时返回 HTTP 200、业务码 447（未找到表单答案！/修改失败！）。 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4085-L4110`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1267-L1272` |
| 6 | 无条件（前置校验通过后执行） | dealOptionCounter 用 redisUtil.get/redisUtil.incr 校验并调整选项计数（diff<0 且余量不足抛「数量已满！」），dealAnswerScore 计算得分异常则抛「保存失败，计算得分异常！」。 | Constants.FIELD_OPTION_COUNT + 字段id:选项id, dealOptionCounter, dealAnswerScore | 选项计数与得分写入 Redis/内存答案对象；失败返回 HTTP 200、业务码 447。 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4119-L4124`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295-L1296` |
| 7 | 无条件（前置校验通过后执行） | 调用 updateStatAns(field, fieldAnswer) 处理统计字段：按答案 id+租户读取 xhy_form_answer（answerMapper.selectByPrimaryKeyWithTenant），并回写统计答案（answerMapper.updateByPrimaryKeySelective）。 | xhy_form_answer, updateStatAns | 统计字段答案被回算更新。 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4127`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4773-L4785` |
| 8 | 无条件（前置校验通过后执行） | dealJump 清理被移除选项的跳题答案，随后把新答案写入 answer.answer 的字段 mapKey、置 updateTime，调用 answerMapper.updateByPrimaryKeySelective(answer) 更新 xhy_form_answer 主答案记录。 | xhy_form_answer, answerMapper.updateByPrimaryKeySelective | 答案记录落库，随后发布修改事件。 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4129-L4134` |
| 9 | 无条件（前置校验通过后执行） | 调用 SpringUtil.publishEvent 发布 MemberModifyEvent（携带 fieldAnswer），供会员资料变更日志等监听方消费。 | MemberModifyEvent, SpringUtil.publishEvent | 事件发布到 Spring 事件总线，由监听方异步处理。 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4136` |
| 10 | 仅在 L4743 if (!StaticFieldPool.bizFields().contains(field.getFieldProperty())) 成立时触发 | 取字段静态映射 StaticFieldPool 与首个答案项的 bizValue/answer，执行 answerMapper.updateSingleColumnById(field.getShId(), staticField, fieldAnswer.getRecordId(), answer) 动态更新业务实体表；无映射或忽略字段时提前返回。 | 业务实体表（动态表名）, answerMapper.updateSingleColumnById | 业务表对应列被更新；自定义字段/忽略字段不写实体表。 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4731-L4744`, `xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L34-36` |

### 5.2 副作用汇总

- **db_write** `xhy_form_answer`：answerMapper.updateByPrimaryKeySelective(answer) 回写字段答案（L4134）与统计字段回算结果（L4785）。（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4134`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4785`）
- **db_write** `业务实体表（digest 标记 <unknown>，按 StaticFieldPool 动态解析）`：answerMapper.updateSingleColumnById(field.getShId(), staticField, fieldAnswer.getRecordId(), answer) 按字段池列名更新业务实体表，受 L4743 分支控制；目标表/列静态无法确定。（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4744`, `xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L34-36`）
- **transaction** `FormServiceImpl.upsertSingleFieldAnswer`：@Transactional(rollbackFor=Exception.class)：答案读取校验、选项计数、得分/统计/跳题处理与答案回写在同一事务，异常整体回滚。（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4073-L4075`）
- **event** `MemberModifyEvent`：SpringUtil.publishEvent(MemberModifyEvent.builder().answer(fieldAnswer).build()) 发布会员资料修改事件。（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4136`）
- **redis** `Constants.FIELD_OPTION_COUNT + 字段id:选项id`：选项计数缓存：diff<0 时 redisUtil.get 校验余量，diff!=0 时 redisUtil.incr 调整计数。（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295-L1296`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1304-L1306`）

### 5.3 边界条件与异常分支

- fieldId 为空，或字段不存在/不属于当前协会 → 返回 HTTP 200、业务码 447（未找到字段信息！）（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L337`）
- 服务内按租户再取字段为空 → 返回 HTTP 200、业务码 447（字段不存在）（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4717`）
- outerModify=true 且字段命中业务字段/校验字段静态池 → 返回 HTTP 200、业务码 447（调用错误！）（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4718-L4720`）
- answerId 非空但答案不存在或不属于该租户 → 返回 HTTP 200、业务码 447（未找到表单答案！）（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4081-L4083`）
- 按 formId+recordId 及回退引用字段均查不到答案，或按页过滤后答案数≠1 → 返回 HTTP 200、业务码 447（未找到表单答案！/修改失败！）（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4094-L4106`）
- 选项计数余量不足（diff<0 且 Redis 计数不足以扣减） → 返回 HTTP 200、业务码 447（选项：xxx，数量已满！）（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1294-L1296`）
- 得分计算抛异常（如非数值答案参与评分） → 返回 HTTP 200、业务码 447（保存失败，计算得分异常！）（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4121-L4124`）
- @RequestShId 上下文注入缺失，或 @RequestBody 校验/解析失败 → 返回 HTTP 200、业务码 426（NoAuthorityException）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）

### 5.4 静态不可判定 / 待核实项

- updateStatAns、dealJump、clearJumpAnswers、recalcStatisticsFields 切片被截断，统计回算与跳题清理的具体写库次数按静态事实推断。
- updateSingleColumnById 的目标业务表与列由 StaticFieldPool 运行期映射决定，静态无法确定具体表名（digest 记 <unknown>）。
- Redis 选项计数以既有缓存值为基数，计数未初始化时 count==null 会直接判定数量已满（依据 L1296）。
- MemberModifyEvent 监听方（如 UserLogAsyncService）的异步落日志细节不在本接口切片内。

### 5.5 静态确定性行为证据表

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
