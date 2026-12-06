# `POST /admin/signUp/cancelRequest` — 取消报名

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `a0e5ccac210cf6c5` |
| 声明路径模板 | `/admin/signUp/cancelRequest` |
| 解析后路径 | `/admin/signUp/cancelRequest` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminSignUpController#cancelRequest(java.lang.Integer,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminSignUpController.java#L315-L327` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：182） |

> Javadoc: 取消报名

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
| 112 | `audit` | `aop.admin-operate-log` | 在业务执行前提取操作摘要并在 finally 中异步记录管理员操作日志（操作人、内容、shId、类型、客户端 IP）；全程异常吞掉并记日志，不会阻断请求也不会修改返回值。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `queryOrForm` | `requestId` | `java.lang.Long` | 是 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（42 处） |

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
| `read` (SELECT) | `xhy_sign_up_request` | 无条件 | `requestMapper.selectByPrimaryKeyWithTenant(requestId,shId)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L412` |
| `read` (SELECT) | `xhy_sign_up_request` | 无条件 | `signUpRequestMapper.selectByIdForUpdate(requestId)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4157` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpRequestMapper.xml#L44-51` |
| `read` (SELECT) | `zp_pay_notify` | 无条件 | `payNotifyMapper.selectByPrimaryKey(notifyId)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L490` |
| `read` (SELECT) | `zp_pay_notify` | 无条件 | `payNotifyMapper.selectByIdForUpdate(notifyId)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L518` / XML `xhy-biz/xhy-biz-order/src/main/resources/com/shy/db/dao/TkPayNotifyMapper.xml#L359-364` |
| `write` (DML) | `xhy_sign_up_request` | L4193 else !(!needAudit) | `requestMapper.updateByPrimaryKeySelective(request)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L969` |
| `read` (SELECT) | `xhy_sign_up_request` | 无条件 | `requestMapper.selectByPrimaryKey(requestId)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpRequestQuerySupport.java#L90` |
| `read` (SELECT) | `xhy_sign_up_info` | L4174 if (userId != -1) | `signUpInfoMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L61` |
| `write` (DML) | `zp_pay_notify` | L4182 if (payNotify.getPayStatus() == 1) | `payNotifyMapper.updateByPrimaryKeySelective(payNotify)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L459` |
| `write` (DML) | `zp_pay_notify` | L4182 else !(payNotify.getPayStatus() == 1) | `payNotifyMapper.logicDeleteById(id)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L177` |
| `read` (SELECT) | `xhy_sign_up_code` | L94 if (request.getCodeId() > 0 && isCompanyCode) | `codeMapper.selectByPrimaryKey(codeId)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpRequestQuerySupport.java#L122` |
| `read` (SELECT) | `xhy_sign_up_user` | L4174 if (userId != -1) | `signUpUserMapper.selectByExample(example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpUserQuerySupport.java#L55` |
| `write` (DML) | `xhy_sign_up_user` | L4193 if (!needAudit) | `signUpUserMapper.updateByExampleSelective(record,example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L228` |
| `read` (SELECT) | `xhy_sign_up_user` | L233 if (registerStatus == RegistrationStatusEnum.SUCCESS.getStatus() \|\| registerStatus == RegistrationStatus...) | `signUpUserMapper.selectByExample(example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L235` |
| `write` (DML) | `xhy_sign_up_code` | L2340 if ((request.getCode() != null \|\| request.getCodeId() > 0) && isCompanyCode) | `codeMapper.updateByPrimaryKeySelective(signUpCode)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L942` |
| `read` (SELECT) | `xhy_sign_up_user` | L4193 if (!needAudit) | `signUpUserMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2376` |
| `read` (SELECT) | `xhy_sign_request_fee` | L4174 if (userId != -1) | `requestFeeMapper.selectByExample(example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpRequestQuerySupport.java#L57` |
| `read` (SELECT) | `xhy_sign_up_fee` | L4174 if (userId != -1) | `feeMapper.getOnlineFeeBySuIdWithTypeInfo(shId,suId)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpFeeQuerySupport.java#L42` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpFeeMapper.xml#L44-53` |
| `read` (SELECT) | `xhy_fee_type` | L4174 if (userId != -1) | `feeMapper.getOnlineFeeBySuIdWithTypeInfo(shId,suId)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpFeeQuerySupport.java#L42` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpFeeMapper.xml#L44-53` |
| `read` (SELECT) | `xhy_sign_up_info` | L233 if (registerStatus == RegistrationStatusEnum.SUCCESS.getStatus() \|\| registerStatus == RegistrationStatus...) | `signUpInfoMapper.selectByExample(example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L136` |
| `read` (SELECT) | `xhy_voucher_record` | L4193 if (!needAudit) | `voucherRecordMapper.selectByExample(example)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L555` |
| `write` (UPDATE) | `xhy_voucher` | L4193 if (!needAudit) | `voucherMapper.recoverVoucherQuantity(voucherId,recoverNum)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L594` / XML `xhy-biz/xhy-biz-order/src/main/resources/com/shy/db/dao/XhyVoucherMapper.xml#L61-67` |
| `write` (DML) | `xhy_voucher_record` | L4193 if (!needAudit) | `voucherRecordMapper.updateByExampleSelective(record,example)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L587` |
| `write` (DML) | `xhy_pay_log` | L382 if (payLog == null) | `payLogMapper.insertSelective(payLog)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2037` |
| `write` (DML) | `xhy_pay_log` | L387 if (payLog != null && payLog.getStatus() == 0) | `payLogMapper.updateByPrimaryKeySelective(payLog)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1991` |
| `read` (SELECT) | `zp_pay_mch` | 无条件 | `payMchMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayMchServiceImpl.java#L61` |
| `read` (SELECT) | `xhy_sign_up_user` | L230 if (registerStatus == RegistrationStatusEnum.SUCCESS.getStatus()) | `signUpUserMapper.selectByExample(example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L100` |
| `read` (SELECT) | `xhy_form_field` | L4193 if (!needAudit) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `write` (DML) | `xhy_user_attend` | L257 if (subjectType != null) | `userAttendMapper.updateByExampleSelective(attend,example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L405` |
| `write` (DML) | `zp_invoice_record` | L377 if (!isPart) | `invoiceRecordMapper.updateByPrimaryKeySelective(invoiceRecord)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L269` |
| `read` (SELECT) | `xhy_global_form_config` | L4193 if (!needAudit) | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_activity` | L202 if (Objects.equals(signUpInfo.getType(),SignUpTypeEnum.ACTIVITY.getType())) | `activityMapper.selectByPrimaryKey(activityId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L38` |
| `read` (SELECT) | `zp_training_course` | L37 if (Objects.equals(signUpType,SignUpTypeEnum.TRAINING.getType())) | `trainingCourseMapper.selectByPrimaryKey(subjectId)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingSignUpReadSpiImpl.java#L39` |
| `read` (SELECT) | `zp_examination` | L49 if (Objects.equals(signUpType,SignUpTypeEnum.EXAM.getType())) | `examinationMapper.selectByPrimaryKey(subjectId)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingSignUpReadSpiImpl.java#L51` |
| `read` (SELECT) | `xhy_continue_education` | L60 if (Objects.equals(signUpType,SignUpTypeEnum.CONTINUE_EDUCATION.getType())) | `continueEducationMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingSignUpReadSpiImpl.java#L64` |
| `write` (DML) | `xhy_user_attend` | L230 if (registerStatus == RegistrationStatusEnum.SUCCESS.getStatus()) | `userAttendMapper.batchInsertSelectiveWithoutGeneratedKeys(attends)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L381` |
| `read` (SELECT) | `xhy_global_config` | L265 if (needUpdateForm) | `xhyGlobalConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberConfigReadSpiImpl.java#L22` |
| `read` (SELECT) | `xhy_form_field` | L1275 if (CommonUtil.collectionIsNotNull(answerList)) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |
| `read` (SELECT) | `xhy_form_answer` | L106 if (record.getInvoiceHeaderAnswer() != null) | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227` |
| `read` (SELECT) | `xhy_form_field` | L106 if (record.getInvoiceHeaderAnswer() != null) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487` |
| `read` (SELECT) | `xhy_user_attend` | L230 if (registerStatus == RegistrationStatusEnum.SUCCESS.getStatus()) | `userAttendMapper.selectByExample(example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendRegistrationWriteSupport.java#L126` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L41 if (request == null) | `new ValidateException("报名请求不存在！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpTenantGuard.java#L42` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L4140 if (snapshot == null \|\| Boolean.TRUE.equals(snapshot.getDeleted())) | `new ValidateException("未找到报名记录！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4141` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L4143 if (!snapshot.getUserId().equals(userId) && userId != -1) | `new ValidateException("没有取消报名的权限！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4144` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L4150 if (Objects.equals(snapshot.getCancelStatus(),0) && userId != -1) | `new ValidateException("取消申请正在审核中，请勿重复提交！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4151` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L4158 if (request == null \|\| Boolean.TRUE.equals(request.getDeleted())) | `new ValidateException("未找到报名记录！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4159` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L4161 if (!request.getUserId().equals(userId) && userId != -1) | `new ValidateException("没有取消报名的权限！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4162` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L4167 if (Objects.equals(request.getCancelStatus(),0) && userId != -1) | `new ValidateException("取消申请正在审核中，请勿重复提交！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4168` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L4170 if (!Objects.equals(request.getPyId(),snapshot.getPyId())) | `new ValidateException("报名支付状态已变化，请重试！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4172` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L4174 if (userId != -1) | `AssertUtils.error(signUpInfo == null,"未找到报名配置！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4224` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L4229 if (payNotify != null && Objects.equals(payNotify.getPayType(),PayTypeEnum.OFFLINE_PAY.getPayType()) && ...) | `AssertUtils.error(checked,"报名人员已签到，无法取消！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4233` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L4174 if (userId != -1) | `AssertUtils.error(Boolean.FALSE.equals(signUpInfo.getCanCancel()),"当前报名不支持取消！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4236` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L4174 if (userId != -1) | `AssertUtils.error(refundStatus == null \|\| refundStatus != 0,"报名当前退款状态不支持取消！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4238` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L4174 if (userId != -1) | `AssertUtils.error(auditStatus == null \|\| (auditStatus != 0 && auditStatus != 1),"报名当前审核状态不支持取消！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4240` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L4174 if (userId != -1) | `AssertUtils.error(!Objects.equals(request.getCancelStatus(),-2),"报名当前取消状态不支持取消！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4242` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L4244 if (signUpInfo.getStartTime() != null && signUpInfo.getEndTime() != null) | `AssertUtils.error(!now.after(signUpInfo.getStartTime()) \|\| !now.before(signUpInfo.getEndTime()),"不在报名有效期内，无法取消！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4245` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L4174 if (userId != -1) | `AssertUtils.error(checked,"报名人员已签到，无法取消！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4248` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(payHandler == null,"未找到对应订单的支付处理器！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2245` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!payHandler.supportRefund(),"当前订单暂不支持退款！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2246` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L110 if (code == null) | `new ValidateException("二维码不合法!")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpRequestQuerySupport.java#L111` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L585 if (payMch == null) | `new ValidateException("未配置支付信息，无法退款！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L586` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L600 if (StringUtils.isBlank(payMch.getPayCert()) && payMch.getType() == 1) | `new ValidateException("未上传支付证书，无法执行退款操作！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L601` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L603 if (StringUtils.isBlank(notify.getTransactionId())) | `new ValidateException("未找到支付记录或非微信交易，无法退款！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L604` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `new ValidateException(e.getErrCodeDes())` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L645` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L2017 if (redisUtil.hasKey(Constants.REFUND_KEY + subjectId)) | `new ValidateException("当前用户已经提交退款申请， 请勿重复提交")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2018` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L185 if (post.getBody() == null) | `new ValidateException("华夏银行退款请求无响应，请稍后重试！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/util/HuaXiaPayUtil.java#L189` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L195 else !("000000".equals(respCode)) | `new ValidateException(decryptBody.getString("respMsg"))` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/util/HuaXiaPayUtil.java#L199` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L147 if ("F".equals(response.get("trans_stat"))) | `new ValidateException(response.get("resp_desc").toString())` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/util/HfPayUtil.java#L148` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L178 if (resJson == null) | `new ValidateException("发起退款失败！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/util/FuiouPayUtil.java#L179` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L182 if (!"000000".equals(respCode)) | `new ValidateException(resJson.getString("result_msg"))` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/util/FuiouPayUtil.java#L183` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L67 if (obj == null) | `new ValidateException("发起退款失败！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/util/YiLingPayUtil.java#L68` |

- **事务/异步/数据源/缓存**：`@DataSource` (`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L516`), `@Transactional` (`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2276`), `@Transactional` (`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L360`), `@Transactional` (`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L554`), `@Transactional` (`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L518`), `@Transactional` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3230`)
- **事件 / Redis / MQ 交互**：`del` (`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2283`); `setRemove` (`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2351`); `delete` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L95`); `delete` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L97`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L101`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L101`); `publishEvent` (`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1721`); `opsForSet` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L517`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L521`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L521`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/182 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminSignUpController#cancelRequest(java.lang.Integer,java.lang.Long)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminSignUpController.java#L315-L327`
- `[L1 service]` `com.shy.db.service.support.SignUpTenantGuard#requireRequest(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpTenantGuard.java#L36-L44`
- `[L1 service]` `com.shy.db.service.impl.SignUpUserServiceImpl#cancelRegistrationAll(java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L729-L732`
- `[L2 service]` `com.shy.db.service.impl.SignUpRequestServiceImpl#getByIdAndShId(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L406-L413`
- `[L2 service]` `com.shy.db.service.impl.SignUpRegistrationServiceImpl#cancelRegistrationAll(java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4097-L4107`
- `[L3 service]` `com.shy.db.service.impl.SignUpRegistrationServiceImpl#refundBeforeCancel(java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4109-L4132`
- `[L3 service]` `com.shy.db.service.impl.SignUpRegistrationServiceImpl#doCancelRegistrationAll(java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4134-L4205`
- `[L4 service]` `com.shy.db.service.impl.SignUpRequestServiceImpl#getRequestWithCode(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L954-L959`
- `[L4 service]` `com.shy.db.service.impl.PayNotifyServiceImpl#getById(java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L488-L491`
- `[L4 component]` `com.shy.db.spi.order.SignUpPaySpiImpl#initiateOrderRefund(java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/spi/order/SignUpPaySpiImpl.java#L77-L85`
- `[L4 service]` `com.shy.db.service.impl.PayNotifyServiceImpl#getByIdForUpdate(java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L508-L519`
- `[L4 service]` `com.shy.db.service.impl.SignUpRegistrationServiceImpl#assertUserCancelable(com.shy.db.entity.XhySignUpRequest,com.shy.db.entity.TkPayNotify)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4207-L4249`（条件：`L4174 if (userId != -1)`）
- `[L4 component]` `com.shy.db.spi.order.SignUpPaySpiImpl#markWaitRefund(java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/spi/order/SignUpPaySpiImpl.java#L87-L97`（条件：`L4182 if (payNotify.getPayStatus() == 1)`）
- `[L4 component]` `com.shy.db.spi.order.SignUpPaySpiImpl#deletePayNotify(java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/spi/order/SignUpPaySpiImpl.java#L118-L121`（条件：`L4182 else !(payNotify.getPayStatus() == 1)`）
- `[L4 service]` `com.shy.db.service.impl.SignUpRegistrationServiceImpl#signUpCancel(com.shy.db.entity.XhySignUpRequest,java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2275-L2284`（条件：`L4193 if (!needAudit)`）
- `[L4 service]` `com.shy.db.service.impl.SignUpRequestServiceImpl#updateRequest(com.shy.db.entity.XhySignUpRequest)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L966-L970`（条件：`L4193 else !(!needAudit)`）
- `[L5 component]` `com.shy.db.service.support.SignUpRequestQuerySupport#getRequestWithCode(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpRequestQuerySupport.java#L86-L99`
- `[L5 service]` `com.shy.db.service.impl.PayNotifyServiceImpl#initiateOrderRefund(com.shy.db.entity.TkPayNotify)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2228-L2256`
- `[L5 service]` `com.shy.db.service.impl.SignUpRegistrationServiceImpl#getListByRequestId(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L207-L211`（条件：`L4174 if (userId != -1)`）
- `[L5 service]` `com.shy.db.service.impl.SignUpRegistrationServiceImpl#hasPositiveRequestFee(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4267-L4277`（条件：`L4174 if (userId != -1)`）
- `[L5 service]` `com.shy.db.service.impl.SignUpInfoServiceImpl#getSignUpInfoById(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L59-L62`（条件：`L4174 if (userId != -1)`）
- `[L5 service]` `com.shy.db.service.impl.SignUpRegistrationServiceImpl#hasOfflineRequestFee(java.lang.Long,com.shy.db.entity.XhySignUpInfo)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4251-L4265`（条件：`L4174 if (userId != -1)`）
- `[L5 service]` `com.shy.db.service.impl.PayNotifyServiceImpl#updateById(com.shy.db.entity.TkPayNotify)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L456-L460`（条件：`L4182 if (payNotify.getPayStatus() == 1)`）
- `[L5 service]` `com.shy.db.service.impl.PayNotifyServiceImpl#delete(java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L175-L178`（条件：`L4182 else !(payNotify.getPayStatus() == 1)`）
