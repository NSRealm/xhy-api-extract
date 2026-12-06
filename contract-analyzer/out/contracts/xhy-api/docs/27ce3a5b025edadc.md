# `POST /mms/practitioner/updateSingleFieldAns` — 编辑单个字段答案

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `27ce3a5b025edadc` |
| 声明路径模板 | `/mms/practitioner/updateSingleFieldAns` |
| 解析后路径 | `/mms/practitioner/updateSingleFieldAns` |
| 访问边界 | 普通 Bearer 令牌（Redis 会话） |
| 处理方法 | `com.shy.mms.controller.MmsPractitionerController#updateSingleFieldAns(com.shy.common.dto.SingleFieldAnswer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/mms/controller/MmsPractitionerController.java#L103-L108` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：72） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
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
| `body` | `singleFieldAnswer` | `com.shy.common.dto.SingleFieldAnswer` | 是 | - |  |

#### 请求对象展开：`singleFieldAnswer` (`com.shy.common.dto.SingleFieldAnswer`)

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

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（13 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：编辑从业登记记录中单个表单字段答案的 POST 接口，需 Bearer 令牌（开发环境内网直连可免登并注入租户身份），并受请求体缓存、签名校验与慢 SQL 日志约束。流程为查登记→查从业→查字段→按 refId 分支处理主体归属及手机号/单位校验，再经 upsertSingleFieldAnswer 更新 xhy_form_answer、按静态字段更新实体表并发布 MemberModifyEvent。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 控制器接收 @RequestBody SingleFieldAnswer，调用 practitionerService.updateSingleFieldAns，成功后 return ResponseUtil.ok() | /mms/practitioner/updateSingleFieldAns | 返回 HTTP 200、业务码 0 的 JSON 响应 | `xhy-api/src/main/java/com/shy/mms/controller/MmsPractitionerController.java#L103-L108`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |
| 2 | 无条件（前置校验通过后执行） | registrationMapper.selectByPrimaryKey 读 xhy_practitioner_registration，非空后 practitionerMapper.selectByPrimaryKey 读 xhy_practitioner；任一为空抛 447（未找到登记记录/未找到从业信息） | xhy_practitioner_registration, xhy_practitioner | 登记记录与从业记录均存在才继续；否则抛 ValidateException（业务码 447） | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L897-L900` |
| 3 | 无条件（前置校验通过后执行） | formService.getFieldById 查 xhy_form_field（fieldMapper.selectByPrimaryKey），为空抛“未找到字段信息！” | xhy_form_field | 查到字段继续；否则抛 ValidateException（业务码 447） | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L901-L902`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3469-L3470` |
| 4 | 仅在 L903 if (formField.getRefId() > 0) 时触发 | getById 按 practitioner.id 查 xhy_actor_type_ref（actorTypeRefMapper.selectByPrimaryKey），并以主体 subjectId 覆盖 recordId | xhy_actor_type_ref | 关联行命中则取 subjectId 作为 recordId（关联行为空则置 null），继续后续校验 | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L903-L906`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L42` |
| 5 | 仅在 L907 if (formField.getFieldProperty().equals(MOBILE.getFieldProperty())) 时触发 | userService.checkMobileWithId 以 selectByExampleLimitOne 查 xhy_user，命中其他用户则抛 447 手机号已被占用 | xhy_user | 手机号未被占用继续；已占用抛 ValidateException（业务码 447） | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L166-L168`, `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L907-L908` |
| 6 | 仅在 L910 if (formField.getFieldProperty().equals(COMPANY_NAME.getFieldProperty())) 时触发 | bindingCompany 查 xhy_user（userMapper.selectByPrimaryKey）与 xhy_company，再 userMapper.updateByPrimaryKeySelective 写 xhy_user | xhy_user, xhy_company | 回填 companyId/authStatus 后提交，xhy_user 被更新 | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L577`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| 7 | 无条件（前置校验通过后执行） | formService.updateSingleFieldAns(fieldAnswer,true,false) 内重新 getFieldById 查 xhy_form_field，并校验 editable/userEditForbidden（违反抛 BizException） | xhy_form_field | 校验通过进入 upsertSingleFieldAnswer；字段不可编辑时抛 BizException | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4716-L4726` |
| 8 | 仅在 L4079 if (fieldAnswer.getAnswerId() != null) 成立时触发 | answerMapper.selectByPrimaryKeyWithTenant(fieldAnswer.getAnswerId(),field.getShId()) 按答案 id+租户读 xhy_form_answer，为空抛 447「未找到表单答案！」 | xhy_form_answer | 取到答案后继续；未找到抛 ValidateException（业务码 447） | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4079-L4084` |
| 9 | 仅在 L4079 else !(fieldAnswer.getAnswerId() != null) 成立时触发 | getAnsByRecordId 经 answerMapper.selectByExample(example) 按 formId+recordId 读 xhy_form_answer；为空则 getRootField 回退引用字段再查，按页过滤后答案数不为 1 抛 447 | xhy_form_answer | 取到唯一页答案后继续；否则抛 447（未找到表单答案！/修改失败！） | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1267-L1272`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4085-L4107` |
| 10 | 无条件（前置校验通过后执行） | updateStatAns：answerMapper.selectByPrimaryKeyWithTenant 查 xhy_form_answer，再 answerMapper.updateByPrimaryKeySelective 更新统计答案 | xhy_form_answer | 统计答案按字段配置更新，返回继续主流程 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4773`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4785` |
| 11 | 无条件（前置校验通过后执行） | 主流程 answerMapper.updateByPrimaryKeySelective(answer) 更新 xhy_form_answer 答案 JSON，随后 SpringUtil.publishEvent(MemberModifyEvent) | xhy_form_answer, MemberModifyEvent | 答案落库并发布会员信息变更事件 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4132-L4136` |
| 12 | 仅在 L4743 if (!StaticFieldPool.bizFields().contains(field.getFieldProperty())) 时触发 | answerMapper.updateSingleColumnById 按 staticField 动态更新实体表单列（目标表名与 SET 列无法静态绑定，记 <unknown>） | <unknown> | 实体表对应列被更新为答案值；staticField 为空或列入忽略表字段时提前返回 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4743-L4744`, `xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L34-L36` |

### 5.2 副作用汇总

- **db_write** `xhy_form_answer`：answerMapper.updateByPrimaryKeySelective(answer) 更新答案 JSON（主流程 L4134）与统计答案（updateStatAns L4785）（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4134`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4785`）
- **db_write** `xhy_user`：companyName 分支 bindingCompany→bindUserCompany：userMapper.updateByPrimaryKeySelective(user) 更新用户单位信息（L577）（`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L577`, `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L910`）
- **db_write** `<unknown>`：字段存在 staticField 且非 bizFields 时 answerMapper.updateSingleColumnById 动态更新实体表单列（目标表名/列无法静态绑定）（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4744`, `xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L34-L36`）
- **transaction** `PractitionerFormServiceImpl.updateSingleFieldAns / FormServiceImpl.updateSingleFieldAns / upsertSingleFieldAnswer`：@Transactional(rollbackFor=Exception.class) 事务边界，任一校验或计算异常整体回滚（`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L895`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4074`）
- **event** `MemberModifyEvent`：SpringUtil.publishEvent(MemberModifyEvent.builder().answer(fieldAnswer).build()) 发布会员信息变更事件（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4136`）
- **redis** `选项计数键（FIELD_OPTION_COUNT 前缀）`：dealOptionCounter 通过 redisUtil.get / redisUtil.incr 维护选项计数，数量不足抛“数量已满！”（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305`）

### 5.3 边界条件与异常分支

- recordId 在 xhy_practitioner_registration 中不存在 → 返回 HTTP 200、业务码 447，提示“未找到登记记录！”（`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L898`）
- 登记记录关联的 xhy_practitioner 不存在 → 返回 HTTP 200、业务码 447，提示“未找到从业信息！”（`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L900`）
- fieldId 对应 xhy_form_field 不存在 → 返回 HTTP 200、业务码 447，提示“未找到字段信息！”（`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L902`）
- 表单服务侧再次按 fieldId 取字段为空 → 返回 HTTP 200、业务码 447，提示“字段不存在”（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4717`）
- MOBILE 字段提交的手机号已被其他用户占用 → 返回 HTTP 200、业务码 447，提示手机号码已被占用及占用者姓名/单位（`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L168`）
- answerId 非空但按租户查不到对应表单答案 → 返回 HTTP 200、业务码 447，提示“未找到表单答案！”（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4083`）
- recordId 路径下查不到答案，或字段所在页答案数不为 1 → 返回 HTTP 200、业务码 447，分别提示“未找到表单答案！”或“修改失败！”（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4096`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4105`）
- 选项计数余量不足（count + diff < 0） → 返回 HTTP 200、业务码 447，提示“选项：xxx，数量已满！”（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296`）

### 5.4 静态不可判定 / 待核实项

- updateSingleColumnById 的目标表与 SET 列由 staticField 动态解析，静态分析未能绑定（<unknown>）
- FormAnswerUtils.normalizePresentAnswers 源码被截断，“至今”等日期展示值的归一化规则未知
- dealOptionCounter、dealAnswerScore、updateStatAns、dealJump 源码被截断，计分与跳题内部规则无法确认
- @OpLogAnnotation(UPDATE_PRACTITIONER_FIELD) 操作日志的落库表与字段未在上下文中给出
- 请求签名与请求体合并过滤器的逐项校验细节由 xhy-common 横切代码实现，未纳入本说明

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_practitioner_registration` | 无条件 | `registrationMapper.selectByPrimaryKey(singleFieldAnswer.getRecordId())` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L897` |
| `read` (SELECT) | `xhy_practitioner` | 无条件 | `practitionerMapper.selectByPrimaryKey(registration.getPractitionerId())` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L899` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByPrimaryKey(fieldId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3470` |
| `read` (SELECT) | `xhy_actor_type_ref` | L903 if (formField.getRefId() > 0) | `actorTypeRefMapper.selectByPrimaryKey(refId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L42` |
| `read` (SELECT) | `xhy_user` | L907 if (formField.getFieldProperty().equals(MOBILE.getFieldProperty())) | `userMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L166` |
| `write` (UPDATE) | `<unknown>` | L4743 if (!StaticFieldPool.bizFields().contains(field.getFieldProperty())) | `answerMapper.updateSingleColumnById(field.getShId(),staticField,fieldAnswer.getRecordId(),answer)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4744` / XML `xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L34-36` |
| `read` (SELECT) | `xhy_user` | L910 if (formField.getFieldProperty().equals(COMPANY_NAME.getFieldProperty())) | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `write` (DML) | `xhy_user` | L910 if (formField.getFieldProperty().equals(COMPANY_NAME.getFieldProperty())) | `userMapper.updateByPrimaryKeySelective(user)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L577` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3480` |
| `read` (SELECT) | `xhy_form_answer` | L4079 if (fieldAnswer.getAnswerId() != null) | `answerMapper.selectByPrimaryKeyWithTenant(fieldAnswer.getAnswerId(),field.getShId())` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4081` |
| `write` (DML) | `xhy_form_answer` | 无条件 | `answerMapper.updateByPrimaryKeySelective(answer)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4134` |
| `read` (SELECT) | `xhy_form_answer` | L4079 else !(fieldAnswer.getAnswerId() != null) | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1271` |
| `read` (SELECT) | `xhy_form_answer` | 无条件 | `answerMapper.selectByPrimaryKeyWithTenant(fieldAnswer.getAnswerId(),field.getShId())` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4773` |
| `write` (DML) | `xhy_form_answer` | 无条件 | `answerMapper.updateByPrimaryKeySelective(answer)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4785` |
| `read` (SELECT) | `xhy_company` | L910 if (formField.getFieldProperty().equals(COMPANY_NAME.getFieldProperty())) | `companyPoolMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L801` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5111` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5120` |
| `read` (SELECT) | `xhy_form_answer` | 无条件 | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6704` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(registration == null,"未找到登记记录！")` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L898` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(practitioner == null,"未找到从业信息！")` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L900` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formField == null,"未找到字段信息！")` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L902` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L167 if (user != null) | `new ValidateException("提交失败，手机号码已被占用！姓名：{}，单位名称：{}",user.getUsername(),user.getCompanyName())` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L168` |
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

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L895`), `@Transactional` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4709`), `@Transactional` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4074`)
- **事件 / Redis / MQ 交互**：`publishEvent` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4136`); `get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295`); `incr` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L209`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211`); `get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`)

**静态分析诊断与截断提示**：

- `[WARNING] SQL_WRITE_TARGET_UNRESOLVED`：SET 的目标列无法全部绑定到具体表。
- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/72 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.mms.controller.MmsPractitionerController#updateSingleFieldAns(com.shy.common.dto.SingleFieldAnswer)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsPractitionerController.java#L103-L108`
- `[L1 service]` `com.shy.db.service.impl.PractitionerServiceImpl#updateSingleFieldAns(com.shy.common.dto.SingleFieldAnswer)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerServiceImpl.java#L291-L294`
- `[L2 service]` `com.shy.db.service.impl.PractitionerFormServiceImpl#updateSingleFieldAns(com.shy.common.dto.SingleFieldAnswer)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L893-L915`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getFieldById(java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3468-L3471`
- `[L3 service]` `com.shy.db.service.impl.ActorTypeRefServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L40-L43`（条件：`L903 if (formField.getRefId() > 0)`）
- `[L3 service]` `com.shy.db.service.impl.UserServiceImpl#checkMobileWithId(java.lang.Integer,java.lang.String,java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L247-L250`（条件：`L907 if (formField.getFieldProperty().equals(MOBILE.getFieldProperty()))`）
- `[L3 service]` `com.shy.db.service.impl.UserServiceImpl#bindingCompany(java.lang.Integer,java.lang.Long,java.lang.String,boolean)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L221-L224`（条件：`L910 if (formField.getFieldProperty().equals(COMPANY_NAME.getFieldProperty()))`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#updateSingleFieldAns(com.shy.common.dto.SingleFieldAnswer,boolean,boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4708-L4712`
- `[L4 service]` `com.shy.db.service.impl.UserWriteServiceImpl#checkMobileWithId(java.lang.Integer,java.lang.String,java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L158-L170`（条件：`L907 if (formField.getFieldProperty().equals(MOBILE.getFieldProperty()))`）
- `[L4 service]` `com.shy.db.service.impl.UserWriteServiceImpl#bindingCompany(java.lang.Integer,java.lang.Long,java.lang.String,boolean)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L259-L270`（条件：`L910 if (formField.getFieldProperty().equals(COMPANY_NAME.getFieldProperty()))`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#updateSingleFieldAns(com.shy.common.dto.SingleFieldAnswer,boolean,boolean,java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4714-L4746`
- `[L5 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47`（条件：`L910 if (formField.getFieldProperty().equals(COMPANY_NAME.getFieldProperty()))`）
- `[L5 service]` `com.shy.db.service.impl.UserWriteServiceImpl#bindUserCompany(com.shy.db.entity.XhyUser,java.lang.Boolean)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L575-L578`（条件：`L910 if (formField.getFieldProperty().equals(COMPANY_NAME.getFieldProperty()))`）
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#getFieldById(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3473-L3481`
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#upsertSingleFieldAnswer(com.shy.db.entity.XhyFormField,com.shy.common.dto.SingleFieldAnswer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4073-L4137`
- `[L6 service]` `com.shy.db.service.impl.UserWriteServiceImpl#applyCompanyId(com.shy.db.entity.XhyUser,java.lang.Long,boolean)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L622-L630`（条件：`L910 if (formField.getFieldProperty().equals(COMPANY_NAME.getFieldProperty()))`）
- `[L6 service]` `com.shy.db.service.impl.UserWriteServiceImpl#resolveCompanyId(java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L614-L620`（条件：`L910 if (formField.getFieldProperty().equals(COMPANY_NAME.getFieldProperty()))`）
- `[L6 other]` `com.shy.common.util.FormAnswerUtils#normalizePresentAnswers(java.util.List,java.lang.String,com.shy.common.entity.FormParamLimit)` → `xhy-common/src/main/java/com/shy/common/util/FormAnswerUtils.java#L75-L88`
- `[L6 service]` `com.shy.db.service.impl.FormServiceImpl#getAnsByRecordId(java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1267-L1272`（条件：`L4079 else !(fieldAnswer.getAnswerId() != null)`）
- `[L6 service]` `com.shy.db.service.impl.FormServiceImpl#getRootField(java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2659-L2669`（条件：`L4091 if (answerList.isEmpty())`）
- `[L6 service]` `com.shy.db.service.impl.FormServiceImpl#dealOptionCounter(com.shy.db.entity.XhyFormField,java.util.List,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1282-L1309`
- `[L6 service]` `com.shy.db.service.impl.FormServiceImpl#dealAnswerScore(com.shy.db.entity.XhyFormAnswer,java.util.List,java.util.List,com.shy.db.entity.XhyFormField)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4279-L4305`
- `[L6 service]` `com.shy.db.service.impl.FormServiceImpl#updateStatAns(com.shy.db.entity.XhyFormField,com.shy.common.dto.SingleFieldAnswer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4757-L4786`
- `[L6 service]` `com.shy.db.service.impl.FormServiceImpl#dealJump(com.shy.db.entity.XhyFormField,java.util.List,com.shy.db.entity.XhyFormAnswer,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4139-L4157`
