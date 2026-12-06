# `POST /minaAdmin/apply_user/payByAdmin` — 秘书处代支付

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `f9ae52b3ce9f6aef` |
| 声明路径模板 | `/minaAdmin/apply_user/payByAdmin` |
| 解析后路径 | `/minaAdmin/apply_user/payByAdmin` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.minaAdmin.controller.MinaAdminMemberApplyController#payByAdmin(java.lang.Long,java.lang.String)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminMemberApplyController.java#L90-L97` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：118） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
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
| `queryOrForm` | `applyId` | `java.lang.Long` | 是 | - |  |
| `queryOrForm` | `payTicket` | `java.lang.String` | 否 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（19 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：秘书处代支付接口（POST /minaAdmin/apply_user/payByAdmin），/minaAdmin 需 Bearer 管理端认证，叠加 @Idempotent 幂等锁与签名/频控。先查申请并校验流程，未建支付单时经 offlinePay 创建线下转账单，随后把支付单更新为已支付、触发 handlerAfterNotify 推进业务与表单答案，最后补记支付流水；写入 xhy_form_answer、xhy_pay_log、xhy_user_message、zp_invoice_record、zp_pay_notify。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | userApplyService.getById 用 memberApplyMapper.selectByPrimaryKey(applyId) 查 xhy_member_apply，fillApplyDetail 经 setApplySubject/getApplyFormId 补主体名与表单 ID | xhy_member_apply, fillApplyDetail | 得到申请明细（主体名、formId、practitionerFormId）供代支付使用 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1215-L1218`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1228-L1240` |
| 2 | 仅在 L712 else !(apply.getApplyType() == 13) 成立时触发 | getApplyFormId 调 getMemberApplyFormId：memberApplyTypeMapper.selectByExampleLimitOne 查 xhy_member_apply_type 取 formId，查不到或为 0 抛 447 | xhy_member_apply_type, formId | 返回到 formId；未配置返回 HTTP 200、业务码 447“未找到对应会员类型的申请表单！” | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L715-L716`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L306-L307` |
| 3 | 无条件（前置校验通过后执行） | payMemberApplyByAdmin 校验：AssertUtils.error(memberApply == null, 未找到申请记录) 与 AssertUtils.error(processId == null, 未找到申请流程) | XhyMemberApply, processId | 校验通过进入代支付；记录不存在或无流程返回 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberApplyPayServiceImpl.java#L61-L62` |
| 4 | 仅在 L66 if (payId == null \|\| payId == 0) 成立时触发 | 组装 MinaPreOrderDto 后调 payHandler.offlinePay：事务内 invoiceService.addRecord 写 zp_invoice_record，saveOrUpdate 按 L183 分支写 zp_pay_notify | zp_invoice_record, zp_pay_notify, TkPayNotify | 创建线下转账支付单并返回 payId；发票记录与支付单落库 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberApplyPayServiceImpl.java#L66-L79`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L442-L460` |
| 5 | 无条件（前置校验通过后执行） | payNotifyService.getById(payId) 读 zp_pay_notify，置 payStatus=1、payTime=now 后 updateById 调 payNotifyMapper.updateByPrimaryKeySelective 更新支付单 | zp_pay_notify, payStatus | 支付单标记为已支付并持久化 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberApplyPayServiceImpl.java#L80-L83`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L456-L459` |
| 6 | 仅在 L3254 if (exist.containsKey(entry.getKey())) 成立时触发 | handlerAfterNotify 处理支付成功后续：answerMapper.batchInsertSelectiveWithoutGeneratedKeys/batchUpdateSelective 写 xhy_form_answer 并发布 UserPersonInfoSyncEvent | xhy_form_answer, UserPersonInfoSyncEvent | 申请业务状态与表单答案推进，异常按 @Transactional 回滚 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5221` |
| 7 | 仅在 L465 if (StringUtils.isNotBlank(payTicket)) 成立时触发 | 调 offlinePayAuditNotifySpi.notifyOfflinePayAudit：查管理员/分会/订阅模板，向 xhy_user_message 写审核通知（批量插入）并缓存 MINA_TOKEN | xhy_user_message, Redis MINA_TOKEN | 对公转账审核通知落库并推送，微信 token 写入缓存 | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L463-L468`, `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L435` |
| 8 | 仅在 L87 if (payLog == null) 成立时触发 | getPayLogByPayId 经 payLogMapper.selectByExampleLimitOne 查 xhy_pay_log；为空时 createPayLog 调 payLogMapper.insertSelective(payLog) 补记支付流水 | xhy_pay_log | 缺流水则插入，接口返回 HTTP 200、业务码 0（ResponseUtil.ok()） | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberApplyPayServiceImpl.java#L86-L89`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2037` |

### 5.2 副作用汇总

- **db_write** `zp_pay_notify`：saveOrUpdate 在 L183 if (payNotify.getId() == null) 时 payNotifyMapper.insertSelective(payNotify)，L183 else !(payNotify.getId() == null) 时 updateByPrimaryKeySelective(payNotify)；updateById 在 L459 无分支更新支付单（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L184`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L186`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L459`）
- **db_write** `xhy_pay_log`：payLogMapper.insertSelective(payLog)，仅在 L87 if (payLog == null) 成立时触发（createPayLog）（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2037`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberApplyPayServiceImpl.java#L87-L88`）
- **db_write** `zp_invoice_record`：invoiceRecordMapper.insertSelective(record)，仅在 L66 if (payId == null || payId == 0) 成立时触发（invoiceService.addRecord）（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L89`）
- **db_write** `xhy_user_message`：userMessageMapper.batchInsertSelectiveWithoutGeneratedKeys(messageList)（L434 if (!messageList.isEmpty())）与 insertSelective(message)（L151 if (messageType != null)）（`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L435`, `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164`）
- **db_write** `xhy_form_answer`：answerMapper.batchInsertSelectiveWithoutGeneratedKeys、batchUpdateSelective、updateByExampleSelective 更新表单答案，仅在 L3254 if (exist.containsKey(entry.getKey())) 成立时触发（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572`）
- **transaction** `本地事务边界`：payMemberApplyByAdmin（L59）、handlerAfterNotify（L102）、formService.saveAnswers（L3230）使用 @Transactional(rollbackFor=Exception.class)；offlinePay 事务段由 transactionTemplate.execute 包裹（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberApplyPayServiceImpl.java#L59`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L102`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3230`）
- **redis** `Redis MINA_TOKEN / FIELD_OPTION_COUNT`：对公转账通知阶段 WxQrCodeUtil 读写 MINA_TOKEN 缓存 get/set(7000s)；表单字段选项计数 redisUtil.get/incr（`xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L52-L78`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295-L1305`）
- **event** `UserPersonInfoSyncEvent`：SpringUtil.publishEvent(new UserPersonInfoSyncEvent(...)) 同步个人用户信息，仅在 L3260 if (updateUserInfo) 成立时触发（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5221`）

### 5.3 边界条件与异常分支

- 缺失必填参数 applyId（MissingServletRequestParameterException） → 返回 HTTP 200、业务码 443（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- applyId 类型转换失败（MethodArgumentTypeMismatchException） → 返回 HTTP 200、业务码 445（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- 未找到申请记录（memberApply == null） → 返回 HTTP 200、业务码 447，提示“未找到申请记录”（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberApplyPayServiceImpl.java#L61`）
- 申请记录缺少流程 processId → 返回 HTTP 200、业务码 447，提示“未找到申请流程”（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberApplyPayServiceImpl.java#L62`）
- 会员类型未配置申请表单（applyType 为空或 formId=0，L712 分支） → 返回 HTTP 200、业务码 447，提示“未找到对应会员类型的申请表单！”（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L307`）
- 支付单已支付（notify.getPayStatus() == 1，L448 分支） → 返回 HTTP 200、业务码 447，提示“订单已支付，请刷新页面查看！”（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L448-L449`）
- 现场支付但开票设置不支持（L434 分支） → 返回 HTTP 200、业务码 447，提示“暂不支持现场支付！”（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L434-L435`）
- 开票必填但订单未选发票或发票抬头答案为空 → 返回 HTTP 200、业务码 447，提示“发票信息必填！”（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L221`）

### 5.4 静态不可判定 / 待核实项

- handlerAfterNotify 为抽象方法，具体子类实现未展开，业务状态推进细节按静态闭包推断。
- offlinePay 的 valid/doSelf/getPaySettingSubjectId 为抽象方法，子类校验与订单生成逻辑未展开。
- @Idempotent 幂等切面的拦截返回码未在静态事实中给出。
- setInvoiceInfo、OfflinePayAuditNotifyServiceImpl 源码被截断，写入顺序按静态闭包推断。
- 通知消息 @Async 推送的线程池与模板内容未展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_member_apply` | 无条件 | `memberApplyMapper.selectByPrimaryKey(applyId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1217` |
| `read` (SELECT) | `zp_pay_notify` | 无条件 | `payNotifyMapper.selectByPrimaryKey(notifyId)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L490` |
| `write` (DML) | `zp_pay_notify` | 无条件 | `payNotifyMapper.updateByPrimaryKeySelective(payNotify)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L459` |
| `read` (SELECT) | `xhy_pay_log` | 无条件 | `payLogMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1472` |
| `write` (DML) | `xhy_pay_log` | L87 if (payLog == null) | `payLogMapper.insertSelective(payLog)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2037` |
| `read` (SELECT) | `zp_pay_invoice_setting` | L66 if (payId == null \|\| payId == 0) | `settingMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayInvoiceSettingServiceImpl.java#L50` |
| `write` (DML) | `zp_pay_notify` | L183 if (payNotify.getId() == null) | `payNotifyMapper.insertSelective(payNotify)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L184` |
| `write` (DML) | `zp_pay_notify` | L183 else !(payNotify.getId() == null) | `payNotifyMapper.updateByPrimaryKeySelective(payNotify)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L186` |
| `read` (SELECT) | `xhy_member_apply_type` | L712 else !(apply.getApplyType() == 13) | `memberApplyTypeMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L306` |
| `read` (SELECT) | `xhy_actor_type` | L1235 if (apply.getPractitionerType() != null && apply.getPractitionerType() > 0) | `practitionerTypeConfigMapper.getTypeInfo(practitionerType)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L89` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102` |
| `read` (SELECT) | `xhy_practitioner_type_config` | L1235 if (apply.getPractitionerType() != null && apply.getPractitionerType() > 0) | `practitionerTypeConfigMapper.getTypeInfo(practitionerType)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L89` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102` |
| `read` (SELECT) | `zp_cert` | L1235 if (apply.getPractitionerType() != null && apply.getPractitionerType() > 0) | `practitionerTypeConfigMapper.getTypeInfo(practitionerType)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L89` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102` |
| `write` (DML) | `zp_invoice_record` | L66 if (payId == null \|\| payId == 0) | `invoiceRecordMapper.insertSelective(record)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L89` |
| `read` (SELECT) | `xhy_admin` | L194 if (!userIds.isEmpty()) | `adminMapper.selectByExample(roleExample)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L198` |
| `read` (SELECT) | `xhy_admin` | L465 if (StringUtils.isNotBlank(payTicket)) | `adminMapper.selectByExample(branchExample)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L218` |
| `write` (DML) | `xhy_user_message` | L434 if (!messageList.isEmpty()) | `userMessageMapper.batchInsertSelectiveWithoutGeneratedKeys(messageList)` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L435` |
| `read` (SELECT) | `xhy_user` | L746 if (apply.getMemberType() == 1) | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `xhy_global_form_config` | L709 if (apply.getApplyType() == 12) | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_admin_user_role` | L465 if (StringUtils.isNotBlank(payTicket)) | `adminUserRoleMapper.selectByExample(example)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminUserRoleServiceImpl.java#L85` |
| `read` (SELECT) | `xhy_global_config` | L66 if (payId == null \|\| payId == 0) | `xhyGlobalConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberConfigReadSpiImpl.java#L22` |
| `write` (DML) | `xhy_user_message` | L151 if (messageType != null) | `userMessageMapper.insertSelective(message)` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164` |
| `read` (SELECT) | `xhy_form_answer` | L106 if (record.getInvoiceHeaderAnswer() != null) | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227` |
| `read` (SELECT) | `xhy_form_field` | L106 if (record.getInvoiceHeaderAnswer() != null) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487` |
| `read` (SELECT) | `zp_chamber` | L465 if (StringUtils.isNotBlank(payTicket)) | `tkChamberMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L28` |
| `read` (SELECT) | `zp_wx_mp_authorize` | L465 if (StringUtils.isNotBlank(payTicket)) | `zpWxMpAuthorizeMapper.selectOneByExample(example)` | `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L50` |
| `read` (SELECT) | `zp_wx_open_fans` | L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...) | `zpWxOpenFansMapper.selectOneByExample(example)` | `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L63` |
| `read` (SELECT) | `xhy_form_field` | L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L242` |
| `read` (SELECT) | `xhy_form_answer` | L4436 if (CollUtil.isNotEmpty(conditions)) | `answerMapper.getByConditions(formId,userId,conditions,result)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4351` / XML `xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L42-48` |
| `read` (SELECT) | `xhy_form_field` | L106 if (record.getInvoiceHeaderAnswer() != null) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `read` (SELECT) | `xhy_form_field` | L106 if (record.getInvoiceHeaderAnswer() != null) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1497` |
| `write` (DML) | `xhy_form_answer` | L3254 if (exist.containsKey(entry.getKey())) | `answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456` |
| `write` (DML) | `xhy_form_answer` | L3254 if (exist.containsKey(entry.getKey())) | `answerMapper.batchUpdateSelective(updateList)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572` |
| `write` (DML) | `xhy_form_answer` | L3254 if (exist.containsKey(entry.getKey())) | `answerMapper.updateByExampleSelective(answer,example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564` |
| `read` (SELECT) | `zp_login` | L465 if (StringUtils.isNotBlank(payTicket)) | `loginMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L42` |
| `read` (SELECT) | `zp_subscribe_template` | L465 if (StringUtils.isNotBlank(payTicket)) | `templateMapper.selectOneByExample(example)` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateConfigServiceImpl.java#L30` |
| `read` (SELECT) | `zp_chamber` | L465 if (StringUtils.isNotBlank(payTicket)) | `chamberMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ShortLinkServiceImpl.java#L36` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(memberApply == null,"未找到申请记录")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberApplyPayServiceImpl.java#L61` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(memberApply.getProcessId() == null,"未找到申请流程")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberApplyPayServiceImpl.java#L62` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L431 if (checkInvoice && payInvoiceSetting != null && payInvoiceSetting.getTicketMust() != null && payInvoice...) | `AssertUtils.error(!order.getInvoice() \|\| CollUtil.isEmpty(order.getInvoiceHeaderAnswer().getAnswers()),"发票信息必填！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L432` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L434 if (order.isLivePay() && payInvoiceSetting != null && !payInvoiceSetting.getLivePay()) | `new ValidateException("暂不支持现场支付！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L435` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L448 if (notify.getPayStatus() != null && notify.getPayStatus() == 1) | `new ValidateException("订单已支付，请刷新页面查看！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L449` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L2017 if (redisUtil.hasKey(Constants.REFUND_KEY + subjectId)) | `new ValidateException("当前用户已经提交退款申请， 请勿重复提交")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2018` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L66 if (payId == null \|\| payId == 0) | `AssertUtils.error(CollUtil.isEmpty(order.getInvoiceHeaderAnswer().getAnswers()),"发票信息必填！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L221` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L712 else !(apply.getApplyType() == 13) | `AssertUtils.error(applyType == null \|\| applyType.getFormId() == 0,"未找到对应会员类型的申请表单！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L307` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L92 if (names.size() > 1 && StringUtils.isNotBlank(selected)) | `AssertUtils.error(!names.contains(selected),"开票项目名称不正确")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/util/InvoiceNameUtils.java#L93` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L128 if (CollUtil.isEmpty(businessInfos)) | `new ValidateException("发票信息保存失败，无效的税号！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L129` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L133 if (businessInfo == null) | `new ValidateException("发票信息保存失败，发票抬头错误！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L134` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L106 if (record.getInvoiceHeaderAnswer() != null) | `AssertUtils.error(formAnswers.getRecordId() == null,"recordId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3232` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L106 if (record.getInvoiceHeaderAnswer() != null) | `AssertUtils.error(formAnswers.getShId() == null,"shId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3233` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L106 if (record.getInvoiceHeaderAnswer() != null) | `AssertUtils.error(formAnswers.getFormId() == null,"formId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3234` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L106 if (record.getInvoiceHeaderAnswer() != null) | `AssertUtils.error(formAnswers.getAnswers() == null,"表单答案不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3235` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | `AssertUtils.error(!pass,"您已提交，请勿重复提交")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3240` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1294 if (diff < 0) | `AssertUtils.error(count == null \|\| Integer.parseInt(count.toString()) + diff < 0,"选项：" + formOption.getT() + "，数量已满！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L3260 if (updateUserInfo) | `new ValidateException(message)` | `xhy-common/src/main/java/com/shy/common/util/FunctionUtils.java#L20` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L465 if (StringUtils.isNotBlank(payTicket)) | `new ValidateException("邮件发送失败!")` | `xhy-common/src/main/java/com/shy/common/sms/MailUtil.java#L75` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberApplyPayServiceImpl.java#L59`), `@Transactional` (`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L102`), `@Transactional` (`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L86`), `@Async` (`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L85`), `@Async` (`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L91`), `@Transactional` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3230`)
- **事件 / Redis / MQ 交互**：`hasKey` (`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2017`); `set` (`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2023`); `hasKey` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L76`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L80`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L80`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L187`); `set` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L189`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L165`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/118 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.minaAdmin.controller.MinaAdminMemberApplyController#payByAdmin(java.lang.Long,java.lang.String)` → `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminMemberApplyController.java#L90-L97`
- `[L1 service]` `com.shy.db.service.impl.UserApplyServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1215-L1218`
- `[L1 service]` `com.shy.db.service.impl.MemberApplyPayServiceImpl#payMemberApplyByAdmin(com.shy.db.entity.XhyMemberApply,java.lang.String)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberApplyPayServiceImpl.java#L58-L90`
- `[L2 service]` `com.shy.db.service.impl.UserApplyServiceImpl#fillApplyDetail(com.shy.db.entity.XhyMemberApply)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1228-L1240`
- `[L2 component]` `com.shy.db.pay.context.PayHandlerContext#getPayHandler(int)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/context/PayHandlerContext.java#L46-L49`
- `[L2 other]` `com.shy.db.pay.handler.AbstractPayHandler#offlinePay(com.shy.db.dto.MinaPreOrderDto,com.shy.db.entity.ZpLogin,boolean)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L420-L471`（条件：`L66 if (payId == null || payId == 0)`）
- `[L2 service]` `com.shy.db.service.impl.PayNotifyServiceImpl#getById(java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L488-L491`
- `[L2 service]` `com.shy.db.service.impl.PayNotifyServiceImpl#updateById(com.shy.db.entity.TkPayNotify)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L456-L460`
- `[L2 other]` `com.shy.db.pay.handler.AbstractPayHandler#handlerAfterNotify(com.shy.db.entity.TkPayNotify)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L99-L103`
- `[L2 service]` `com.shy.db.service.impl.PayNotifyServiceImpl#getPayLogByPayId(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1467-L1473`
- `[L2 service]` `com.shy.db.service.impl.PayNotifyServiceImpl#createPayLog(java.lang.Integer,java.lang.Integer,java.math.BigDecimal,java.util.List,int,int)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2012-L2039`（条件：`L87 if (payLog == null)`）
- `[L3 service]` `com.shy.db.service.impl.UserApplyAuditServiceImpl#setApplySubject(com.shy.db.entity.XhyMemberApply)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L737-L754`
- `[L3 service]` `com.shy.db.service.impl.UserApplyAuditServiceImpl#getApplyFormId(com.shy.db.entity.XhyMemberApply)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L704-L718`
- `[L3 service]` `com.shy.db.service.impl.PractitionerServiceImpl#getTypeInfo(java.lang.Long)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerServiceImpl.java#L87-L91`（条件：`L1235 if (apply.getPractitionerType() != null && apply.getPractitionerType() > 0)`）
- `[L3 other]` `com.shy.db.pay.handler.AbstractPayHandler#valid(com.shy.db.dto.MinaPreOrderDto,com.shy.db.entity.ZpLogin)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L91-L97`（条件：`L66 if (payId == null || payId == 0)`）
- `[L3 other]` `com.shy.db.pay.handler.AbstractPayHandler#getPaySettingSubjectId(java.lang.Long)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L418-L418`（条件：`L66 if (payId == null || payId == 0)`）
- `[L3 service]` `com.shy.db.service.impl.PayInvoiceSettingServiceImpl#getPayInvoiceSetting(java.lang.Integer,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayInvoiceSettingServiceImpl.java#L44-L51`（条件：`L66 if (payId == null || payId == 0)`）
- `[L3 other]` `com.shy.db.pay.handler.AbstractPayHandler#setInvoiceInfo(com.shy.db.dto.MinaPreOrderDto,com.shy.db.service.InvoiceService,java.math.BigDecimal,com.shy.db.entity.ZpPayInvoiceSetting)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L217-L236`（条件：`L66 if (payId == null || payId == 0)`）
- `[L3 other]` `com.shy.db.pay.handler.AbstractPayHandler#doSelf(com.shy.db.dto.MinaPreOrderDto,com.shy.db.entity.ZpLogin)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L83-L89`（条件：`L66 if (payId == null || payId == 0)`）
- `[L3 service]` `com.shy.db.service.impl.PayNotifyServiceImpl#saveOrUpdate(com.shy.db.entity.TkPayNotify)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L181-L188`（条件：`L66 if (payId == null || payId == 0)`）
- `[L3 service]` `com.shy.db.service.impl.OfflinePayAuditNotifyServiceImpl#notifyOfflinePayAudit(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfflinePayAuditNotifyServiceImpl.java#L46-L82`（条件：`L465 if (StringUtils.isNotBlank(payTicket))`）
- `[L3 other]` `com.shy.common.util.RedisUtil#hasKey(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L68-L82`（条件：`L2015 if (status == 0 && type == 2 && CollUtil.isNotEmpty(subjectIds))`）
- `[L3 other]` `com.shy.common.util.RedisUtil#set(java.lang.String,java.lang.Object,long)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L176-L198`（条件：`L2015 if (status == 0 && type == 2 && CollUtil.isNotEmpty(subjectIds))`）
- `[L3 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`（条件：`L87 if (payLog == null)`）
