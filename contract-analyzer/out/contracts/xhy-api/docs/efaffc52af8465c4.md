# `GET /mms/pay/invoiceInfo` — 查询支付单发票信息

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `efaffc52af8465c4` |
| 声明路径模板 | `/mms/pay/invoiceInfo` |
| 解析后路径 | `/mms/pay/invoiceInfo` |
| 访问边界 | 普通 Bearer 令牌（Redis 会话） |
| 处理方法 | `com.shy.mms.controller.MmsPayController#invoiceInfo(java.lang.Integer,com.shy.common.auth.entity.XhyPrincipal)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/mms/controller/MmsPayController.java#L230-L239` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：20） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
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
| `query` | `pyId` | `java.lang.Integer` | 是 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `principal` | `auth.loginInfo` | 是 | `com.shy.common.auth.entity.XhyPrincipal` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（2 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：GET /mms/pay/invoiceInfo：按支付单 pyId 查询该支付单关联的发票信息（含动态表单答案）。接口要求 Bearer 令牌并注入 @LoginInfo 主体；requireUserPayNotify 先读 zp_pay_notify 并校验归属，invoiceId 为空或 0 时直接返回空结果，否则 getByIdWithForm 读 zp_invoice_record 并装配 xhy_global_form_config、xhy_form_answer、xhy_form_field（含 Redis 选项计数回填），老数据兜底生成答案。静态闭包内无写库、无 Feign、无事务。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 绑定 @RequestParam Integer pyId（必填）并注入 @LoginInfo principal。 | pyId, XhyPrincipal | 参数就绪；pyId 缺失返回 443、类型转换失败返回 445。 | `xhy-api/src/main/java/com/shy/mms/controller/MmsPayController.java#L230-L233`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97` |
| 2 | 无条件（前置校验通过后执行） | requireUserPayNotify：requirePrincipalShId 与 requirePrincipalUserId 校验主体，payNotifyService.getById(pyId) → payNotifyMapper.selectByPrimaryKey 读 zp_pay_notify，并校验 deleted/shId/userId 归属。 | zp_pay_notify | 得到支付单；归属不符返回 447「未找到当前用户的支付单！」，无有效 userId 抛 NeedLoginException。 | `xhy-api/src/main/java/com/shy/mms/controller/MmsPayController.java#L316-L324`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L488-L491` |
| 3 | 仅在 L235 if (notify.getInvoiceId() == null \|\| notify.getInvoiceId() == 0) 成立时触发 | 返回 ResponseUtil.ok()，不再查询发票。 | TkPayNotify | HTTP 200 业务码 0，data 为空（该支付单未开票）。 | `xhy-api/src/main/java/com/shy/mms/controller/MmsPayController.java#L235-L237` |
| 4 | 无条件（前置校验通过后执行） | invoiceService.getByIdWithForm(invoiceId) → invoiceRecordMapper.selectByPrimaryKey(invoiceId) 读 zp_invoice_record。 | zp_invoice_record | 得到发票记录（可能为 null）。 | `xhy-api/src/main/java/com/shy/mms/controller/MmsPayController.java#L238`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L190-L194` |
| 5 | 仅在 L195 if (record != null) 成立时触发 | formService.getGlobalFormConfig(record.shId) 读 xhy_global_form_config，按 getFormId 选表单；getAnsByRecordIdLimitOne 读 xhy_form_answer 与 xhy_form_field（含 shId=0 系统字段），回填选项计数 Redis。 | xhy_global_form_config, xhy_form_answer, xhy_form_field | 发票记录填充抬头与接收人答案；Redis 读取异常被静默吞掉。 | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L195-L199`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L33-L38` |
| 6 | 仅在 L201 if (record.getInvoiceHeaderAnswer() == null && record.getInvoiceReceiverAnswer() == null) 成立时触发 | genInvoiceFormAnswer 兼容老数据：再读 xhy_global_form_config，按表单读 xhy_form_field，反射 zp_invoice_record 字段生成抬头/接收人答案。 | xhy_form_field, ZpInvoiceRecord | 填充兼容答案；无字段配置时答案保持 null。 | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L201-L223`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L81-L94` |
| 7 | 无条件（前置校验通过后执行） | ResponseUtil.ok(invoiceRecord) 返回发票信息。 | ZpInvoiceRecord | HTTP 200 业务码 0，data 为发票记录（记录不存在时为 null）。 | `xhy-api/src/main/java/com/shy/mms/controller/MmsPayController.java#L238`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **redis** `Constants.FIELD_OPTION_COUNT（表单选项计数）`：读取 Redis 缓存回填表单选项计数（RedisUtil.get，异常静默吞掉；只读不写）。（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L44-L55`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146`）

### 5.3 边界条件与异常分支

- 缺少必填参数 pyId → 返回 HTTP 200、业务码 443。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`）
- pyId 参数类型转换失败 → 返回 HTTP 200、业务码 445。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`）
- 登录主体为空或缺少 shId → 返回 HTTP 200、业务码 447，提示「未找到当前登录协会！」。（`xhy-api/src/main/java/com/shy/mms/controller/MmsPayController.java#L360`）
- 登录主体无有效 userId（为空或小于等于 0） → 抛出 NeedLoginException，经全局异常处理返回 HTTP 200（登录态失效）。（`xhy-api/src/main/java/com/shy/mms/controller/MmsPayController.java#L365-L366`）
- 支付单不存在、已删除或 shId/userId 与当前主体不符 → 返回 HTTP 200、业务码 447，提示「未找到当前用户的支付单！」。（`xhy-api/src/main/java/com/shy/mms/controller/MmsPayController.java#L320-L323`）
- 支付单 invoiceId 为空或 0 → 返回 HTTP 200、业务码 0，data 为空（不开票）。（`xhy-api/src/main/java/com/shy/mms/controller/MmsPayController.java#L235-L237`）
- invoiceId 对应发票记录不存在 → getByIdWithForm 返回 null，最终 HTTP 200、业务码 0，data 为 null。（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L192-L205`, `xhy-api/src/main/java/com/shy/mms/controller/MmsPayController.java#L238`）
- Redis 读取选项计数异常 → 异常被静默捕获，选项计数保持 null，不影响发票信息返回。（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L44-L55`）

### 5.4 静态不可判定 / 待核实项

- getFormId 依赖 invoicingTo/specialTicket 与全局表单配置；xhy_global_form_config 缺失时直接解引用可能空指针，闭包未给出兜底。
- formConfig.subjectPoolForm(formId) 的池表单映射规则未在切片展开，答案记录定位细节无法完全确认。
- Redis 选项计数键由其它写接口维护，本接口只读，缓存内容与刷新时机不在闭包内。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_pay_notify` | 无条件 | `payNotifyMapper.selectByPrimaryKey(notifyId)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L490` |
| `read` (SELECT) | `zp_invoice_record` | 无条件 | `invoiceRecordMapper.selectByPrimaryKey(invoiceId)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L193` |
| `read` (SELECT) | `zp_invoice_record` | 无条件 | `invoiceRecordMapper.selectByPrimaryKeyWithTenant(invoiceId,shId)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L194` |
| `read` (SELECT) | `xhy_global_form_config` | L195 if (record != null) | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_form_answer` | L195 if (record != null) | `answerMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L51` |
| `read` (SELECT) | `xhy_form_field` | L195 if (record != null) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `read` (SELECT) | `xhy_form_field` | L201 if (record.getInvoiceHeaderAnswer() == null && record.getInvoiceReceiverAnswer() == null) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(notify == null \|\| Objects.equals(notify.getDeleted(),1) \|\| !Objects.equals(notify.getShId(),shId) \|\| !Objects.equals(notify.getUserId(),userId...` | `xhy-api/src/main/java/com/shy/mms/controller/MmsPayController.java#L320` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(principal == null \|\| principal.getShId() == null,"未找到当前登录协会！")` | `xhy-api/src/main/java/com/shy/mms/controller/MmsPayController.java#L360` |
| `com.shy.common.exception.NeedLoginException` | `-` | L365 if (principal == null \|\| principal.getUserId() == null \|\| principal.getUserId() <= 0) | `new NeedLoginException()` | `xhy-api/src/main/java/com/shy/mms/controller/MmsPayController.java#L366` |

- **事件 / Redis / MQ 交互**：`get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.mms.controller.MmsPayController#invoiceInfo(java.lang.Integer,com.shy.common.auth.entity.XhyPrincipal)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsPayController.java#L230-L239`
- `[L1 controller]` `com.shy.mms.controller.MmsPayController#requireUserPayNotify(java.lang.Integer,com.shy.common.auth.entity.XhyPrincipal)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsPayController.java#L316-L325`
- `[L1 service]` `com.shy.db.service.impl.InvoiceServiceImpl#getByIdWithForm(java.lang.Long)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L185-L188`
- `[L2 controller]` `com.shy.mms.controller.MmsPayController#requirePrincipalShId(com.shy.common.auth.entity.XhyPrincipal)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsPayController.java#L359-L362`
- `[L2 controller]` `com.shy.mms.controller.MmsPayController#requirePrincipalUserId(com.shy.common.auth.entity.XhyPrincipal)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsPayController.java#L364-L369`
- `[L2 service]` `com.shy.db.service.impl.PayNotifyServiceImpl#getById(java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L488-L491`
- `[L2 service]` `com.shy.db.service.impl.InvoiceServiceImpl#getByIdWithForm(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L190-L206`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584`（条件：`L195 if (record != null)`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getAnsByRecordIdLimitOne(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1430-L1434`（条件：`L195 if (record != null)`）
- `[L3 service]` `com.shy.db.service.impl.InvoiceServiceImpl#getFormId(com.shy.db.entity.ZpInvoiceRecord,com.shy.db.entity.XhyGlobalFormConfig)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L229-L232`（条件：`L195 if (record != null)`）
- `[L3 service]` `com.shy.db.service.impl.InvoiceServiceImpl#genInvoiceFormAnswer(com.shy.db.entity.ZpInvoiceRecord)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L208-L227`（条件：`L201 if (record.getInvoiceHeaderAnswer() == null && record.getInvoiceReceiverAnswer() == null)`）
- `[L4 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39`（条件：`L195 if (record != null)`）
- `[L4 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getAnsByRecordIdLimitOne(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L41-L57`（条件：`L195 if (record != null)`）
- `[L4 service]` `com.shy.db.service.impl.InvoiceServiceImpl#genInvoiceBySubjectType(com.shy.db.entity.ZpInvoiceRecord,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L234-L261`（条件：`L201 if (record.getInvoiceHeaderAnswer() == null && record.getInvoiceReceiverAnswer() == null)`）
- `[L5 component]` `com.shy.db.service.support.FormFieldReadSupport#getFormAllFields(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L30-L39`（条件：`L195 if (record != null)`）
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230`（条件：`L201 if (record.getInvoiceHeaderAnswer() == null && record.getInvoiceReceiverAnswer() == null)`）
- `[L6 component]` `com.shy.db.service.support.FormFieldReadSupport#fillOptionCounter(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L41-L56`（条件：`L195 if (record != null)`）
- `[L6 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L75-L79`（条件：`L201 if (record.getInvoiceHeaderAnswer() == null && record.getInvoiceReceiverAnswer() == null)`）
- `[L7 other]` `com.shy.common.util.RedisUtil#get(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146`（条件：`L47 if (e.getCounterEnable() && e.getOption() != null)`）
- `[L7 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L81-L98`（条件：`L201 if (record.getInvoiceHeaderAnswer() == null && record.getInvoiceReceiverAnswer() == null)`）
