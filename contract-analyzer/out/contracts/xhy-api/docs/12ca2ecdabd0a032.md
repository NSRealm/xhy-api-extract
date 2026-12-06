# `POST /admin/signUp/auditRequest` — 报名请求审核

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `12ca2ecdabd0a032` |
| 声明路径模板 | `/admin/signUp/auditRequest` |
| 解析后路径 | `/admin/signUp/auditRequest` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminSignUpController#auditRequest(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.String,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminSignUpController.java#L284-L297` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：232） |

> Javadoc: 报名请求审核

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
| 80 | `paramInjection` | `param.request-user` | 服务端从登录会话自动向标注 @RequestUser 的 Long 形参注入当前用户 userId（调用方无需也不能通过请求参数伪造）；value=true 时要求已登录且已绑定用户，value=false 时游客默认注入 0L。 |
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
| `queryOrForm` | `requestId` | `java.lang.Long` | 是 | - |  |
| `queryOrForm` | `auditStatus` | `java.lang.Integer` | 否 | `1` |  |
| `queryOrForm` | `note` | `java.lang.String` | 否 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |
| `optUserId` | `auth.user` | 是 | `java.lang.Long` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（40 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端报名请求审核接口（POST /admin/signUp/auditRequest）。需管理端 Bearer 令牌与 /admin 主体类型校验，@RequestShId/@RequestUser 注入当前租户与操作人，requestId 必填、auditStatus 默认 1。流程先按租户校验报名请求存在，再在事务外对审核拒绝且微信已支付订单发起退款，然后在 transactionTemplate 内写审核结果并校验支付到账，按通过/拒绝分支更新报名人员、同步签到与证书、发布消息事件；审核通过还会触发异步自动开票，联动写发票、支付日志、表单答案等多张表。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（进入接口后首先执行） | 控制器注入 shId/optUserId 后调用 signUpTenantGuard.requireRequest(requestId, shId)，经 getByIdAndShId 按 id+sh_id 查询 xhy_sign_up_request | xhy_sign_up_request, requestId | requestId 缺失返回业务码 443；请求不存在抛 ValidateException（报名请求不存在！）业务码 447；注入缺失返回 426 | `xhy-api/src/main/java/com/shy/admin/controller/AdminSignUpController.java#L284-L297`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpTenantGuard.java#L36-L44`, `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95` |
| 2 | 无条件（租户归属校验通过后执行） | auditRequest 校验审核状态：auditStatus==0 时直接抛 ValidateException | auditStatus | 非法状态抛 ValidateException（审核状态值不合法！），业务码 447 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1013-L1017` |
| 3 | 仅在 L1037 if (!Integer.valueOf(-1).equals(auditStatus)) 不成立（审核拒绝）且 L1046 if (notify == null \|\| notify.getRefundStatus() != 0 \|\| notify.getPayStatus() != 1) 不成立、支付方式为微信支付时触发退款 | refundBeforeAudit 在事务外取报名请求与 zp_pay_notify，调 signUpPaySpi.initiateOrderRefund(pyId) 发起微信退款并返回 wechatRefunded=true | zp_pay_notify, 支付网关退款 | 退款成功返回 true 供事务内复刻直接返回语义；非拒绝/未支付/已退款/非微信支付均跳过，退款抛异常则中止后续写库 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1035-L1056`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L541-L545` |
| 4 | 无条件（退款前置未抛异常时执行） | transactionTemplate.executeWithoutResult 内执行 doAuditRequest：requestMapper.updateByPrimaryKeySelective(request) 更新 xhy_sign_up_request 的审核状态/备注/审核时间/审核人，再 signUpInfoMapper.selectByPrimaryKey 读取 xhy_sign_up_info，忽略状态再次更新后返回 | xhy_sign_up_request, xhy_sign_up_info | 审核字段落库；忽略状态（IGNORE）仅更新审核字段后结束；异常触发事务回滚 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1064-L1075`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L966-L970`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1095-L1100` |
| 5 | 仅在 L1077 if (request.getPyId() > 0) 成立时触发；其中非微信支付标记待退款仅在 L1088 if (!notify.getPayType().equals(PayTypeEnum.MINA_PAY.getPayType())) 成立时触发 | 校验支付到账：非审核后缴费、审核通过但订单未支付且非现场支付时抛异常；拒绝且已支付时非微信支付调 signUpPaySpi.markWaitRefund，经 payNotifyMapper.updateByPrimaryKeySelective(payNotify) 更新 zp_pay_notify 后直接返回 | zp_pay_notify | 未到账抛 ValidateException（报名所需支付金额尚未到账！）业务码 447；待退款分支只写审核字段与退款标记 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1077-L1092`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L459` |
| 6 | 仅在 L1125 if (auditStatus == 1) 成立时触发；直报名/分销码子分支同时仅在 L1129 if (request.getCodeId() == 0 \|\| !isCompanyCode) 成立时触发 | 按 needPay/livePay 计算 registrationStatus 后 signUpUserMapper.batchUpdateSelective(needUpdates) 更新 xhy_sign_up_user，并发布培训学员变更、扫码批量与被代报名人短信事件 | xhy_sign_up_user | 报名人员状态置为 SUCCESS/AFTER_TO_PAY/SUCCESS_LIVE_PAY，回填 expireTime，管理员备注为空时带入审核备注 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1125-L1157`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L166-L172` |
| 7 | 仅在 L1158 if (registerStatus == RegistrationStatusEnum.SUCCESS.getStatus()) 成立时触发 | userAttendWriteService.syncRegistrationAttends 经 userAttendMapper.batchInsertSelectiveWithoutGeneratedKeys(attends) 写 xhy_user_attend；addToCertAward 用 Redis 集合 SIGN_CERT_AWARD 记录资格；request.isLive 时发布 SignUpOfflinePayConfirmedEvent | xhy_user_attend, Redis SIGN_CERT_AWARD | 生成签到记录、记录证书资格；现场单发布补签事件 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L381`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1158-L1168` |
| 8 | 仅在 L1129 else !(request.getCodeId() == 0 \|\| !isCompanyCode) 成立时触发 | 购买企业码场景发布 SignUpQrCodeEvent(codeId, subjectId, type) 生成企业码小程序码，不改报名人员状态 | SignUpQrCodeEvent | 由事件监听器异步生成企业小程序码 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1169-L1172` |
| 9 | 仅在 L1125 if (auditStatus == 1) 不成立（审核拒绝/取消）时触发；直报名需同时满足 L1178 if (request.getCodeId() == 0 \|\| !isCompanyCode) | 将报名人员报名状态置为取消并 signUpUserMapper.batchUpdateSelective(needUpdates) 批量更新 xhy_sign_up_user，同时恢复表单选项计数 | xhy_sign_up_user | 报名人员状态改为取消；退款已在事务外完成或已标记待退款 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1174-L1178`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L171` |
| 10 | 仅在 L1125 if (auditStatus == 1) 成立时触发 signUpPaySpi.autoInvoice；电子发票信息更新仅在 L106 if (expireIn == null \|\| !expireIn.equals(eleInvoice.getExpireIn())) 成立时触发 | 审核通过后异步自动开票：invoiceRecordMapper.updateByPrimaryKeySelective(invoiceRecord) 更新 zp_invoice_record、zpInvoiceOperateLogMapper.insertSelective(row) 写 zp_invoice_operate_log、eleInvoiceMapper.updateByPrimaryKeySelective(eleInvoice) 更新 xhy_ele_invoice_info | zp_invoice_record, zp_invoice_operate_log, xhy_ele_invoice_info | 开票记录状态推进并写开票操作日志；电子发票配置信息按需更新 | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L269`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L390`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/EleInvoiceServiceImpl.java#L62` |
| 11 | 仅在 L1088 if (!notify.getPayType().equals(PayTypeEnum.MINA_PAY.getPayType())) 成立时触发 zp_pay_notify 更新；xhy_pay_log 插入仅在 L382 if (payLog == null) 成立、更新仅在 L387 if (payLog != null && payLog.getStatus() == 0) 成立时触发 | 自动开票链路回写支付通知与支付日志：payNotifyMapper.updateByPrimaryKeySelective(payNotify) 更新 zp_pay_notify、payLogMapper.insertSelective(payLog)/updateByPrimaryKeySelective(payLog) 写 xhy_pay_log | zp_pay_notify, xhy_pay_log | 支付通知状态与支付回调日志落库，供开票状态回写 | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2037`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1991` |
| 12 | xhy_invoice_retry 删除仅在 L60 if (task == null) 成立时触发，upsertBatch 写 xhy_invoice_retry仅在 L1862 if (failReason != null) 成立时触发；xhy_form_answer 写库仅在 L3254 if (exist.containsKey(entry.getKey())) 成立时触发 | 开票失败时 invoiceRetryMapper.deleteByInvoiceRecordId(invoiceRecordId)/upsertBatch(Collections.singletonList(task)) 维护 xhy_invoice_retry；answerMapper.batchInsertSelectiveWithoutGeneratedKeys/batchUpdateSelective/updateByExampleSelective 批量写 xhy_form_answer | xhy_invoice_retry, xhy_form_answer | 失败任务进入重试表并记录失败类型；开票所需表单答案按新增/覆盖落库 | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceRetryServiceImpl.java#L62`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceRetryServiceImpl.java#L65`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456` |

### 5.2 副作用汇总

- **db_write** `xhy_sign_up_request`：requestMapper.updateByPrimaryKeySelective(request) 更新审核状态/备注/审核时间/审核人（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L969`）
- **db_write** `xhy_sign_up_user`：signUpUserMapper.batchUpdateSelective(needUpdates) 按审核结果批量更新报名人员报名状态/有效期/管理员备注（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L171`）
- **db_write** `zp_pay_notify`：payNotifyMapper.updateByPrimaryKeySelective(payNotify) 标记待退款/更新支付通知状态（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L459`）
- **db_write** `xhy_user_attend`：userAttendMapper.batchInsertSelectiveWithoutGeneratedKeys(attends) 审核通过且报名成功时同步签到记录（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L381`）
- **db_write** `zp_invoice_operate_log`：zpInvoiceOperateLogMapper.insertSelective(row) 记录开票操作日志（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L390`）
- **db_write** `zp_invoice_record`：invoiceRecordMapper.updateByPrimaryKeySelective(invoiceRecord) 更新发票记录状态（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L269`）
- **db_write** `xhy_invoice_retry`：invoiceRetryMapper.deleteByInvoiceRecordId(invoiceRecordId) 与 invoiceRetryMapper.upsertBatch(Collections.singletonList(task)) 维护开票失败重试任务（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceRetryServiceImpl.java#L62`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceRetryServiceImpl.java#L65`）
- **db_write** `xhy_pay_log`：payLogMapper.insertSelective(payLog) 与 payLogMapper.updateByPrimaryKeySelective(payLog) 写支付回调日志（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2037`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1991`）
- **db_write** `xhy_ele_invoice_info`：eleInvoiceMapper.updateByPrimaryKeySelective(eleInvoice) 更新电子发票配置/缓存信息（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/EleInvoiceServiceImpl.java#L62`）
- **db_write** `xhy_form_answer`：answerMapper.batchInsertSelectiveWithoutGeneratedKeys / batchUpdateSelective / updateByExampleSelective 批量写开票所需表单答案（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572`）
- **transaction** `transactionTemplate 审核写库事务 + @Async autoInvoice + @Transactional 退款/表单保存`：审核写库在 transactionTemplate.executeWithoutResult 内提交；doRefund/autoRefund 与 saveAnswers 为 @Transactional(rollbackFor=Exception.class)；自动开票 autoInvoice 标注 @Async 异步执行（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1023-L1024`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1790`）
- **event** `Spring ApplicationEvent（SignUpAgentSmsEvent/SignUpOfflinePayConfirmedEvent/SignUpQrCodeEvent/SignUpAuditResultEvent/TrainingStudentChangedEvent/ActivityUserScanCodeBatchEvent）`：审核通过/拒绝时发布报名结果、短信通知、扫码、培训学员变更等事件，由监听器异步处理（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1155`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1195`）
- **redis** `SIGN_CERT_AWARD / AUTO_INVOICE_ID / REFUND_KEY / FIELD_OPTION_COUNT / THIRD_REFUND_ID / INVOICE_TOKEN_REFRESH_LOCK`：审核链路写证书资格集合、自动开票标识、退款幂等键、表单选项计数与发票 Token 刷新锁（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpCertServiceImpl.java#L247`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1845`）
- **other** `支付网关退款（signUpPaySpi.initiateOrderRefund）`：审核拒绝且微信支付已支付时在事务外发起外部退款 HTTP 调用，退款失败直接抛出由调用方重试（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1053-L1056`）

### 5.3 边界条件与异常分支

- 必填参数 requestId 缺失 → 返回 HTTP 200、业务码 443（缺少必填请求参数）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`）
- requestId/auditStatus 参数类型转换或绑定失败 → 返回 HTTP 200、业务码 445（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- shId/optUserId 上下文注入缺失（@RequestShId/@RequestUser 抛 NoAuthorityException） → 返回 HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- 报名请求不存在或不属于当前租户 → 返回 HTTP 200、业务码 447（报名请求不存在！）（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpTenantGuard.java#L42`）
- auditStatus 传入 0（非法审核状态） → 返回 HTTP 200、业务码 447（审核状态值不合法！）（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1016`）
- 非审核后缴费订单审核通过但支付金额未到账且非现场支付 → 返回 HTTP 200、业务码 447（报名所需支付金额尚未到账！）（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1082`）
- 审核通过时订单支付状态未完成（对公转账审核未处理） → 返回 HTTP 200、业务码 447（请先处理对公转账审核！）（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1203`）
- 审核拒绝退款时未找到订单支付处理器或该订单不支持退款 → 返回 HTTP 200、业务码 447（未找到对应订单的支付处理器！/当前订单暂不支持退款！）（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2245`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2246`）

### 5.4 静态不可判定 / 待核实项

- auditStatus 常量取值（1 通过、-1 拒绝、IGNORE/APPROVE 具体值）未在摘要中给出。
- 自动开票为 @Async 异步链路，写库结果与主接口返回解耦，失败仅落重试表。
- 下游按支付类型策略分发（zp_pay_mch.type）走不同网关，具体分支依赖运行时数据。
- 源码切片截断（24/230 方法），退款/开票外部 HTTP 的超时与重试细节未体现。
- FormServiceImpl 写 xhy_form_answer 的完整触发路径被截断，仅按静态事实列出。
- checkPayStatus（L1200-L1206）源码未展示，仅依据异常事实推断校验内容。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_sign_up_request` | 无条件 | `requestMapper.selectByPrimaryKeyWithTenant(requestId,shId)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L412` |
| `read` (SELECT) | `zp_pay_notify` | 无条件 | `payNotifyMapper.selectByPrimaryKey(notifyId)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L490` |
| `write` (DML) | `xhy_sign_up_request` | 无条件 | `requestMapper.updateByPrimaryKeySelective(request)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L969` |
| `read` (SELECT) | `xhy_sign_up_info` | 无条件 | `signUpInfoMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L61` |
| `write` (DML) | `xhy_sign_up_user` | L1129 if (request.getCodeId() == 0 \|\| !isCompanyCode) | `signUpUserMapper.batchUpdateSelective(needUpdates)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L171` |
| `read` (SELECT) | `xhy_sign_up_request` | 无条件 | `requestMapper.selectByPrimaryKey(requestId)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpRequestQuerySupport.java#L48` |
| `write` (DML) | `zp_pay_notify` | L1088 if (!notify.getPayType().equals(PayTypeEnum.MINA_PAY.getPayType())) | `payNotifyMapper.updateByPrimaryKeySelective(payNotify)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L459` |
| `read` (SELECT) | `xhy_sign_up_user` | L1129 if (request.getCodeId() == 0 \|\| !isCompanyCode) | `signUpUserMapper.selectByExample(example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpUserQuerySupport.java#L55` |
| `read` (SELECT) | `xhy_sign_request_fee` | L1129 if (request.getCodeId() == 0 \|\| !isCompanyCode) | `requestFeeMapper.selectByExample(example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpRequestQuerySupport.java#L57` |
| `read` (SELECT) | `xhy_sign_up_code` | L1125 if (auditStatus == 1) | `codeMapper.selectByPrimaryKey(codeId)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpRequestQuerySupport.java#L122` |
| `read` (SELECT) | `xhy_activity` | L202 if (Objects.equals(signUpInfo.getType(),SignUpTypeEnum.ACTIVITY.getType())) | `activityMapper.selectByPrimaryKey(activityId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L38` |
| `read` (SELECT) | `zp_training_course` | L37 if (Objects.equals(signUpType,SignUpTypeEnum.TRAINING.getType())) | `trainingCourseMapper.selectByPrimaryKey(subjectId)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingSignUpReadSpiImpl.java#L39` |
| `read` (SELECT) | `zp_examination` | L49 if (Objects.equals(signUpType,SignUpTypeEnum.EXAM.getType())) | `examinationMapper.selectByPrimaryKey(subjectId)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingSignUpReadSpiImpl.java#L51` |
| `read` (SELECT) | `xhy_continue_education` | L60 if (Objects.equals(signUpType,SignUpTypeEnum.CONTINUE_EDUCATION.getType())) | `continueEducationMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingSignUpReadSpiImpl.java#L64` |
| `write` (DML) | `xhy_user_attend` | L1158 if (registerStatus == RegistrationStatusEnum.SUCCESS.getStatus()) | `userAttendMapper.batchInsertSelectiveWithoutGeneratedKeys(attends)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L381` |
| `read` (SELECT) | `xhy_form_field` | L1178 if (request.getCodeId() == 0 \|\| !isCompanyCode) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `read` (SELECT) | `xhy_company_business` | L1835 if (invoiceRecord.getInvoicingTo() != 1) | `companyBusinessMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/CompanyBusinessQueryServiceImpl.java#L45` |
| `write` (DML) | `zp_invoice_operate_log` | L1125 if (auditStatus == 1) | `zpInvoiceOperateLogMapper.insertSelective(row)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L390` |
| `write` (DML) | `zp_invoice_record` | L1125 if (auditStatus == 1) | `invoiceRecordMapper.updateByPrimaryKeySelective(invoiceRecord)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L269` |
| `write` (DELETE) | `xhy_invoice_retry` | L60 if (task == null) | `invoiceRetryMapper.deleteByInvoiceRecordId(invoiceRecordId)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceRetryServiceImpl.java#L62` / XML `xhy-biz/xhy-biz-order/src/main/resources/com/shy/db/dao/XhyInvoiceRetryMapper.xml#L68-71` |
| `write` (INSERT) | `xhy_invoice_retry` | L1862 if (failReason != null) | `invoiceRetryMapper.upsertBatch(Collections.singletonList(task))` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceRetryServiceImpl.java#L65` / XML `xhy-biz/xhy-biz-order/src/main/resources/com/shy/db/dao/XhyInvoiceRetryMapper.xml#L28-44` |
| `read` (SELECT) | `xhy_global_form_config` | L1178 if (request.getCodeId() == 0 \|\| !isCompanyCode) | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `write` (DML) | `xhy_pay_log` | L382 if (payLog == null) | `payLogMapper.insertSelective(payLog)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2037` |
| `read` (SELECT) | `zp_pay_mch` | 无条件 | `payMchMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayMchServiceImpl.java#L61` |
| `read` (SELECT) | `xhy_user_attend` | L1158 if (registerStatus == RegistrationStatusEnum.SUCCESS.getStatus()) | `userAttendMapper.selectByExample(example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendRegistrationWriteSupport.java#L126` |
| `read` (SELECT) | `xhy_ele_invoice_info` | L1125 if (auditStatus == 1) | `eleInvoiceMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/EleInvoiceServiceImpl.java#L57` |
| `read` (SELECT) | `zp_invoice_record` | L1125 if (auditStatus == 1) | `invoiceRecordMapper.selectByPrimaryKey(invoiceId)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L193` |
| `read` (SELECT) | `zp_invoice_record` | L1125 if (auditStatus == 1) | `invoiceRecordMapper.selectByPrimaryKeyWithTenant(invoiceId,shId)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L194` |
| `read` (SELECT) | `xhy_global_config` | L1835 if (invoiceRecord.getInvoicingTo() != 1) | `globalConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L58` |
| `read` (SELECT) | `xhy_activity` | L2492 if (activityResourceReadSpi != null) | `xhyActivityMapper.selectByPrimaryKey(activityId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/activity/spi/ActivityResourceReadSpiImpl.java#L94` |
| `write` (DML) | `xhy_ele_invoice_info` | L106 if (expireIn == null \|\| !expireIn.equals(eleInvoice.getExpireIn())) | `eleInvoiceMapper.updateByPrimaryKeySelective(eleInvoice)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/EleInvoiceServiceImpl.java#L62` |
| `read` (SELECT) | `xhy_global_config` | L265 if (needUpdateForm) | `xhyGlobalConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberConfigReadSpiImpl.java#L22` |
| `read` (SELECT) | `xhy_form_field` | L1275 if (CommonUtil.collectionIsNotNull(answerList)) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |
| `read` (SELECT) | `xhy_form_answer` | L195 if (record != null) | `answerMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L51` |
| `read` (SELECT) | `xhy_sign_up_request` | L2501 if (noteFields.contains("participantName")) | `signUpUserMapper.getPaySubjectInfoByPayIds(ids,shId)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpPaySubjectResolverImpl.java#L72` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L1481-1496` |
| `read` (SELECT) | `xhy_sign_up_user` | L2501 if (noteFields.contains("participantName")) | `signUpUserMapper.getPaySubjectInfoByPayIds(ids,shId)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpPaySubjectResolverImpl.java#L72` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L1481-1496` |
| `read` (SELECT) | `zp_chamber_branch` | L2516 if (noteFields.contains("branchId")) | `chamberBranchMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L276` |
| `read` (SELECT) | `xhy_form_answer` | L106 if (record.getInvoiceHeaderAnswer() != null) | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227` |
| `read` (SELECT) | `xhy_form_field` | L106 if (record.getInvoiceHeaderAnswer() != null) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487` |
| `read` (SELECT) | `xhy_sign_up_request` | L2059 if (OrderTypeEnum.signUpOrderTypes().contains(notify.getOrderType())) | `signUserFeeMapper.getSignUserFees(shId,notifyId,goodsName)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpPayQuerySupport.java#L130` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUserFeeMapper.xml#L83-101` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L41 if (request == null) | `new ValidateException("报名请求不存在！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpTenantGuard.java#L42` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1015 if (auditStatus == 0) | `new ValidateException("审核状态值不合法！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1016` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1080 if (!signUpInfo.getPayAfterAudit() && auditStatus == 1 && notify.getPayStatus() != 1 && !notify.getPayTy...) | `new ValidateException("报名所需支付金额尚未到账！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1082` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1202 if (notify.getPayStatus() != 1) | `new ValidateException("请先处理对公转账审核！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1203` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1129 if (request.getCodeId() == 0 \|\| !isCompanyCode) | `AssertUtils.error(signUpRequest == null,"未找到报名记录！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L2247` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(payHandler == null,"未找到对应订单的支付处理器！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2245` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!payHandler.supportRefund(),"当前订单暂不支持退款！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2246` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L110 if (code == null) | `new ValidateException("二维码不合法!")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpRequestQuerySupport.java#L111` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L585 if (payMch == null) | `new ValidateException("未配置支付信息，无法退款！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L586` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L600 if (StringUtils.isBlank(payMch.getPayCert()) && payMch.getType() == 1) | `new ValidateException("未上传支付证书，无法执行退款操作！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L601` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L603 if (StringUtils.isBlank(notify.getTransactionId())) | `new ValidateException("未找到支付记录或非微信交易，无法退款！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L604` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `new ValidateException(e.getErrCodeDes())` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L645` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L46 if (companyBusiness != null) | `AssertUtils.error(!Objects.equals(buyerName,companyBusiness.getCompanyName()),"发票抬头税号不一致！请核对，抬头：{}，税号：{}",companyBusiness.getCompanyName(),companyBusiness.getCr...` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/CompanyBusinessQueryServiceImpl.java#L47` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L46 else !(companyBusiness != null) | `AssertUtils.error(CollUtil.isEmpty(businessInfos),"税号不合法！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/CompanyBusinessQueryServiceImpl.java#L50` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L46 else !(companyBusiness != null) | `AssertUtils.error(!Objects.equals(buyerName,companyBusinessInfo.getCompanyName()),"发票抬头税号不一致！请核对，抬头：{}，税号：{}",companyBusinessInfo.getCompanyName(),companyBusine...` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/CompanyBusinessQueryServiceImpl.java#L52` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1294 if (diff < 0) | `AssertUtils.error(count == null \|\| Integer.parseInt(count.toString()) + diff < 0,"选项：" + formOption.getT() + "，数量已满！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L2017 if (redisUtil.hasKey(Constants.REFUND_KEY + subjectId)) | `new ValidateException("当前用户已经提交退款申请， 请勿重复提交")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2018` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L185 if (post.getBody() == null) | `new ValidateException("华夏银行退款请求无响应，请稍后重试！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/util/HuaXiaPayUtil.java#L189` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L195 else !("000000".equals(respCode)) | `new ValidateException(decryptBody.getString("respMsg"))` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/util/HuaXiaPayUtil.java#L199` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L147 if ("F".equals(response.get("trans_stat"))) | `new ValidateException(response.get("resp_desc").toString())` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/util/HfPayUtil.java#L148` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L178 if (resJson == null) | `new ValidateException("发起退款失败！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/util/FuiouPayUtil.java#L179` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L182 if (!"000000".equals(respCode)) | `new ValidateException(resJson.getString("result_msg"))` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/util/FuiouPayUtil.java#L183` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L67 if (obj == null) | `new ValidateException("发起退款失败！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/util/YiLingPayUtil.java#L68` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L71 if ("FAIL".equals(obj.getString("result_code"))) | `new ValidateException(obj.getString("result_msg"))` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/util/YiLingPayUtil.java#L72` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1835 if (invoiceRecord.getInvoicingTo() != 1) | `AssertUtils.error(globalConfig == null,"参数错误！")` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/PayChamberConfigProviderImpl.java#L37` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L61 if (!"E0000".equals(data.getString("code"))) | `new ValidateException(data.getString("describe"))` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/NuoNuoEleInvoiceUtil.java#L62` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1125 if (auditStatus == 1) | `new ValidateException(e.getMessage())` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L209` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L128 if (CollUtil.isEmpty(businessInfos)) | `new ValidateException("发票信息保存失败，无效的税号！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L129` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L133 if (businessInfo == null) | `new ValidateException("发票信息保存失败，发票抬头错误！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L134` |

- **事务/异步/数据源/缓存**：`@Async` (`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1790`), `@Transactional` (`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L360`), `@Transactional` (`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L554`), `@Transactional` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3230`)
- **事件 / Redis / MQ 交互**：`publishEvent` (`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1155`); `publishEvent` (`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1164`); `publishEvent` (`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1171`); `publishEvent` (`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1195`); `publishEvent` (`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1707`); `publishEvent` (`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1754`); `sSet` (`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpCertServiceImpl.java#L247`); `sSet` (`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1845`); `set` (`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L629`); `opsForSet` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L437`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/232 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminSignUpController#auditRequest(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.String,java.lang.Long)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminSignUpController.java#L284-L297`
- `[L1 service]` `com.shy.db.service.support.SignUpTenantGuard#requireRequest(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpTenantGuard.java#L36-L44`
- `[L1 service]` `com.shy.db.service.impl.SignUpUserServiceImpl#auditRequest(java.lang.Long,java.lang.Integer,java.lang.String,java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L593-L596`
- `[L2 service]` `com.shy.db.service.impl.SignUpRequestServiceImpl#getByIdAndShId(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L406-L413`
- `[L2 service]` `com.shy.db.service.impl.SignUpRegistrationServiceImpl#auditRequest(java.lang.Long,java.lang.Integer,java.lang.String,java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1013-L1025`
- `[L3 service]` `com.shy.db.service.impl.SignUpRegistrationServiceImpl#refundBeforeAudit(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1027-L1057`
- `[L3 service]` `com.shy.db.service.impl.SignUpRegistrationServiceImpl#doAuditRequest(java.lang.Long,java.lang.Integer,java.lang.String,java.lang.Long,boolean)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1059-L1198`
- `[L4 service]` `com.shy.db.service.impl.SignUpRequestServiceImpl#getRequestById(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L541-L545`
- `[L4 service]` `com.shy.db.service.impl.PayNotifyServiceImpl#getById(java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L488-L491`
- `[L4 component]` `com.shy.db.spi.order.SignUpPaySpiImpl#initiateOrderRefund(java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/spi/order/SignUpPaySpiImpl.java#L77-L85`
- `[L4 service]` `com.shy.db.service.impl.SignUpRequestServiceImpl#updateRequest(com.shy.db.entity.XhySignUpRequest)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L966-L970`
- `[L4 service]` `com.shy.db.service.impl.SignUpInfoServiceImpl#getSignUpInfoById(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L59-L62`
- `[L4 component]` `com.shy.db.spi.order.SignUpPaySpiImpl#markWaitRefund(java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/spi/order/SignUpPaySpiImpl.java#L87-L97`（条件：`L1088 if (!notify.getPayType().equals(PayTypeEnum.MINA_PAY.getPayType()))`）
- `[L4 service]` `com.shy.db.service.impl.SignUpRegistrationServiceImpl#checkPayStatus(com.shy.db.entity.TkPayNotify)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1200-L1206`（条件：`L1103 if (request.getPyId() > 0 && auditStatus == SignUpAuditStatusEnum.APPROVE.getType())`）
- `[L4 service]` `com.shy.db.service.impl.SignUpRequestServiceImpl#checkIsCompanyCode(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L343-L353`（条件：`L1125 if (auditStatus == 1)`）
- `[L4 service]` `com.shy.db.service.impl.SignUpRegistrationServiceImpl#getListByRequestId(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L207-L211`（条件：`L1129 if (request.getCodeId() == 0 || !isCompanyCode)`）
- `[L4 service]` `com.shy.db.service.impl.SignUpFeeServiceImpl#getSignUpFee(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L2244-L2256`（条件：`L1129 if (request.getCodeId() == 0 || !isCompanyCode)`）
- `[L4 service]` `com.shy.db.service.impl.SignUpUserBasicServiceImpl#batchUpdate(java.util.List)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L166-L172`（条件：`L1129 if (request.getCodeId() == 0 || !isCompanyCode)`）
- `[L4 service]` `com.shy.db.service.impl.SignUpRegistrationServiceImpl#publishTrainingStudentEvent(com.shy.db.entity.XhySignUpInfo,java.util.List)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1687-L1709`（条件：`L1129 if (request.getCodeId() == 0 || !isCompanyCode)`）
- `[L4 service]` `com.shy.db.service.impl.SignUpRegistrationServiceImpl#publishScanCodeEvents(java.util.List)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1738-L1756`（条件：`L1129 if (request.getCodeId() == 0 || !isCompanyCode)`）
- `[L4 service]` `com.shy.db.service.impl.UserAttendWriteServiceImpl#syncRegistrationAttends(java.util.List)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L73-L80`（条件：`L1158 if (registerStatus == RegistrationStatusEnum.SUCCESS.getStatus())`）
- `[L4 service]` `com.shy.db.service.impl.SignUpRegistrationServiceImpl#addToCertAward(com.shy.db.entity.XhySignUpInfo,com.shy.db.entity.XhySignUpUser)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L3517-L3519`（条件：`L1158 if (registerStatus == RegistrationStatusEnum.SUCCESS.getStatus())`）
- `[L4 component]` `com.shy.db.spi.order.SignUpPaySpiImpl#autoInvoice(java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/spi/order/SignUpPaySpiImpl.java#L99-L106`（条件：`L1125 if (auditStatus == 1)`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#recoverOptionCounter(java.lang.Integer,java.util.List,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6498-L6502`（条件：`L1178 if (request.getCodeId() == 0 || !isCompanyCode)`）
