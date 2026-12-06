# `POST /admin/signUp/deleteUser` — 删除报名人员

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `b1cbc95ab41c68de` |
| 声明路径模板 | `/admin/signUp/deleteUser` |
| 解析后路径 | `/admin/signUp/deleteUser` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminSignUpController#deleteUser(java.lang.Integer,java.lang.Long,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminSignUpController.java#L497-L503` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：34） |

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
| `queryOrForm` | `signUserId` | `java.lang.Long` | 是 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |
| `loginUserId` | `auth.user` | 是 | `java.lang.Long` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端删除报名人员接口（POST /admin/signUp/deleteUser），需管理员 Bearer 令牌且主体类型为 admin，租户由 @RequestShId 注入、操作人由 @RequestUser 注入，并受请求签名与请求体缓存等横切规则约束。入口先用 signUpTenantGuard.requireSignUser 按 id+shId 校验报名人员归属，随后在 @Transactional 事务内发布删除场景事件、逻辑删除报名人员、扣减报名申请数量、清理抽签号 Redis、恢复表单选项计数并回退代金券次数；共写 xhy_sign_up_user、xhy_sign_up_request、xhy_voucher、xhy_voucher_record 四张表。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 调用 signUpTenantGuard.requireSignUser(signUserId, shId)，内部以 signUpUserMapper.selectByPrimaryKeyWithTenant(id,shId) 按 id+shId 查询当前租户报名人员 | xhy_sign_up_user | 查不到时抛 ValidateException(“报名人员不存在！”)，业务码 447；查到则继续删除流程 | `xhy-api/src/main/java/com/shy/admin/controller/AdminSignUpController.java#L499-L502`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpTenantGuard.java#L49-L54` |
| 2 | 无条件（前置校验通过后执行） | signUpUserService.deleteUser 转入 SignUpRegistrationServiceImpl.deleteUser（@Transactional(rollbackFor=Exception.class)），以 signUpUserMapper.selectByPrimaryKey(id) 重查报名人员并 AssertUtils.check，再经 signUpInfoMapper.selectByPrimaryKey(id) 读报名事项 | xhy_sign_up_user, xhy_sign_up_info | 记录缺失时抛 BizException（业务码 447），查询结果供后续联动使用 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2654-L2658`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L82-L85` |
| 3 | 无条件（前置校验通过后执行） | applicationContext.publishEvent(new SignUpSceneEvent(SignUpSceneOperateEnum.DELETED, shId, subjectId, type, [SignUpSceneUserBo], userId)) 发布删除报名场景事件 | SignUpSceneEvent | 由 activity、examination 等监听方联动清座位、删考试记录 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1728-L1735` |
| 4 | 无条件（前置校验通过后执行） | signUpUserMapper.logicDeleteById(signUserId) 逻辑删除报名人员，写入 xhy_sign_up_user | xhy_sign_up_user | 该报名人员被标记删除，不再参与后续查询 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2663` |
| 5 | 无条件（前置校验通过后执行） | 以 requestMapper.selectByPrimaryKey(requestId) 查询报名申请，并 AssertUtils.check(signUpRequest != null, 未找到报名请求！) | xhy_sign_up_request | 申请不存在时抛 BizException（业务码 447），事务回滚 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2664-L2665`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpRequestQuerySupport.java#L47-L48` |
| 6 | 无条件（前置校验通过后执行） | 先 setBuyNum(buyNum-1)，再 requestMapper.updateByPrimaryKeySelective(request) 更新 xhy_sign_up_request 的报名数量 | xhy_sign_up_request | 报名申请 buyNum 减 1，同时刷新 updateTime | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2666-L2668`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L967-L969` |
| 7 | 仅在 L2670 if (signUpUser.getDrawNo() != null && signUpUser.getDrawNo() > 0) 成立时触发 | redisUtil.setRemove(Constants.ACTIVITY_DRAW + signUpUser.getSuId(), signUpUser.getDrawNo()) 移除抽签号/考号集合成员 | Redis ACTIVITY_DRAW 集合 | 抽签号从 Redis 集合移除；Redis 异常被吞掉并返回 0 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2670-L2671`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L515-L521` |
| 8 | 无条件（前置校验通过后执行） | formService.recoverOptionCounter(shId, [signUserId], formId) 先 getAnsByRecordIds 查 xhy_form_answer，经 getGlobalFormConfig 读 xhy_global_form_config 解析 poolForm，再查 xhy_form_field | xhy_form_answer, xhy_global_form_config, xhy_form_field | 得到该报名人的表单答案与字段定义，用于恢复选项计数 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6499-L6501`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| 9 | 仅在 L1275 if (CommonUtil.collectionIsNotNull(answerList)) 成立时触发 | recoverOptionCounter(answerList, formId) 经 getFieldMap 取 counterEnable 字段后 dealOptionCounter，用 redisUtil.get / redisUtil.incr 回补 FIELD_OPTION_COUNT 计数 | Redis FIELD_OPTION_COUNT | 计数器字段选项数量回补；diff<0 时抛 447 选项已满 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1274-L1279`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295-L1305` |
| 10 | 无条件（前置校验通过后执行） | voucherSpi.recoverVoucherRecord(requestId, [signUserId], optUserId) → VoucherServiceImpl.recoverVoucherRecord 查 xhy_voucher_record，按 voucherId 汇总 useQuantity 后 recoverVoucherQuantity，再 updateRecordByRequestId 置 CANCELLED | xhy_voucher_record, xhy_voucher | 代金券次数恢复、代金券使用记录置为撤销（均在 @Transactional 内） | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/spi/order/VoucherSpiImpl.java#L31-L34`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L519-L539` |

### 5.2 副作用汇总

- **db_write** `xhy_sign_up_user`：signUpUserMapper.logicDeleteById(signUserId) 逻辑删除报名人员（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2663`）
- **db_write** `xhy_sign_up_request`：requestMapper.updateByPrimaryKeySelective(request) 更新 buyNum（减 1）与 updateTime（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L969`）
- **db_write** `xhy_voucher`：voucherMapper.recoverVoucherQuantity(voucherId,recoverNum) 恢复代金券可用次数（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L594`, `xhy-biz/xhy-biz-order/src/main/resources/com/shy/db/dao/XhyVoucherMapper.xml#L61-L67`）
- **db_write** `xhy_voucher_record`：voucherRecordMapper.updateByExampleSelective(record,example) 将代金券使用记录置为撤销（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L587`）
- **transaction** `SignUpRegistrationServiceImpl.deleteUser / VoucherServiceImpl.recoverVoucherRecord`：两处 @Transactional(rollbackFor=Exception.class)，写库与事件发布处于同一事务边界（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2654`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L518`）
- **event** `SignUpSceneEvent(SignUpSceneOperateEnum.DELETED)`：applicationContext.publishEvent 发布删除报名场景事件，联动清座位、删考试记录（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1734`）
- **redis** `Constants.ACTIVITY_DRAW + suId / Constants.FIELD_OPTION_COUNT`：仅在 L2670 if (signUpUser.getDrawNo() != null && signUpUser.getDrawNo() > 0) 成立时 setRemove 抽签号；并按 counterEnable 字段 incr 回补选项计数（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2671`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305`）

### 5.3 边界条件与异常分支

- 缺少必填查询参数 signUserId → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException 统一处理）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- signUserId 非数字或参数类型转换失败 → 返回 HTTP 200、业务码 445（MethodArgumentTypeMismatchException）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- 上下文注入缺失（@RequestShId / @RequestUser 解析不到身份） → 返回 HTTP 200、业务码 426（NoAuthorityException）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- signUserId 对应报名人员不存在或不属于当前 shId（仅在 L51 if (signUpUser == null) 成立时） → 返回 HTTP 200、业务码 447，提示“报名人员不存在！”（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpTenantGuard.java#L52`）
- 事务内二次校验失败（signUpUser 或 signUpRequest 为空，AssertUtils.check 不通过） → 返回 HTTP 200、业务码 447（BizException），事务回滚（`xhy-common/src/main/java/com/shy/common/util/AssertUtils.java#L9-L13`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2656-L2665`）
- 恢复表单选项计数时 diff<0（仅在 L1294 if (diff < 0) 成立时） → 返回 HTTP 200、业务码 447，提示“选项：xxx，数量已满！”（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1294-L1296`）

### 5.4 静态不可判定 / 待核实项

- sourceSlices 仅保留 24/34 个核心方法，被截断的辅助方法行为未完全纳入。
- Redis 抽签号移除与选项计数回补先于数据库事务提交执行，不受事务回滚保护，失败补偿无法静态确认。
- voucherSpi.recoverVoucherRecord 内 queryRecordByRequestId 的分批与上限策略未在切片中给出。
- 删除场景事件的各监听方（activity、examination）具体处理逻辑不在切片范围内。
- 表单选项计数以 Redis 为准，Redis 与库内计数不一致时的修复策略无法静态判定。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `xhy_sign_up_user` | 无条件 | `signUpUserMapper.logicDeleteById(signUserId)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2663` |
| `read` (SELECT) | `xhy_sign_up_user` | 无条件 | `signUpUserMapper.selectByPrimaryKeyWithTenant(id,shId)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L93` |
| `read` (SELECT) | `xhy_sign_up_user` | 无条件 | `signUpUserMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L84` |
| `read` (SELECT) | `xhy_sign_up_info` | 无条件 | `signUpInfoMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L61` |
| `write` (DML) | `xhy_sign_up_request` | 无条件 | `requestMapper.updateByPrimaryKeySelective(request)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L969` |
| `read` (SELECT) | `xhy_sign_up_request` | 无条件 | `requestMapper.selectByPrimaryKey(requestId)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpRequestQuerySupport.java#L48` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `read` (SELECT) | `xhy_voucher_record` | 无条件 | `voucherRecordMapper.selectByExample(example)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L555` |
| `write` (UPDATE) | `xhy_voucher` | 无条件 | `voucherMapper.recoverVoucherQuantity(voucherId,recoverNum)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L594` / XML `xhy-biz/xhy-biz-order/src/main/resources/com/shy/db/dao/XhyVoucherMapper.xml#L61-67` |
| `write` (DML) | `xhy_voucher_record` | 无条件 | `voucherRecordMapper.updateByExampleSelective(record,example)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L587` |
| `read` (SELECT) | `xhy_global_form_config` | 无条件 | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_form_field` | L1275 if (CommonUtil.collectionIsNotNull(answerList)) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L51 if (signUpUser == null) | `new ValidateException("报名人员不存在！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpTenantGuard.java#L52` |
| `com.shy.common.exception.BizException` | `-` | L10 if (!expression) | `new BizException(message)` | `xhy-common/src/main/java/com/shy/common/util/AssertUtils.java#L11` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1294 if (diff < 0) | `AssertUtils.error(count == null \|\| Integer.parseInt(count.toString()) + diff < 0,"选项：" + formOption.getT() + "，数量已满！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2654`), `@Transactional` (`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L518`)
- **事件 / Redis / MQ 交互**：`setRemove` (`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2671`); `publishEvent` (`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1734`); `opsForSet` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L517`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L521`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L521`); `get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295`); `incr` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/34 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminSignUpController#deleteUser(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminSignUpController.java#L497-L503`
- `[L1 service]` `com.shy.db.service.support.SignUpTenantGuard#requireSignUser(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpTenantGuard.java#L46-L54`
- `[L1 service]` `com.shy.db.service.impl.SignUpUserServiceImpl#deleteUser(java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L709-L712`
- `[L2 service]` `com.shy.db.service.impl.SignUpUserServiceImpl#getByIdAndShId(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L149-L152`
- `[L2 service]` `com.shy.db.service.impl.SignUpRegistrationServiceImpl#deleteUser(java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2653-L2677`
- `[L3 service]` `com.shy.db.service.impl.SignUpUserBasicServiceImpl#getByIdAndShId(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L87-L94`
- `[L3 service]` `com.shy.db.service.impl.SignUpUserBasicServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L82-L85`
- `[L3 other]` `com.shy.common.util.AssertUtils#check(boolean,java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/AssertUtils.java#L9-L13`
- `[L3 service]` `com.shy.db.service.impl.SignUpInfoServiceImpl#getSignUpInfoById(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L59-L62`
- `[L3 service]` `com.shy.db.service.impl.SignUpRegistrationServiceImpl#publishDeletedSceneEvent(com.shy.db.entity.XhySignUpInfo,com.shy.db.entity.XhySignUpUser,java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1725-L1736`
- `[L3 service]` `com.shy.db.service.impl.SignUpRequestServiceImpl#getRequestById(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L541-L545`
- `[L3 service]` `com.shy.db.service.impl.SignUpRequestServiceImpl#updateRequest(com.shy.db.entity.XhySignUpRequest)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L966-L970`
- `[L3 other]` `com.shy.common.util.RedisUtil#setRemove(java.lang.String,java.lang.Object[])` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L508-L523`（条件：`L2670 if (signUpUser.getDrawNo() != null && signUpUser.getDrawNo() > 0)`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#recoverOptionCounter(java.lang.Integer,java.util.List,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6498-L6502`
- `[L3 component]` `com.shy.db.spi.order.VoucherSpiImpl#recoverVoucherRecord(java.lang.Long,java.util.List,java.lang.Long)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/spi/order/VoucherSpiImpl.java#L31-L34`
- `[L4 component]` `com.shy.db.service.support.SignUpRequestQuerySupport#getRequestById(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpRequestQuerySupport.java#L44-L49`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getAnsByRecordIds(java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6203-L6226`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#recoverOptionCounter(java.util.List,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1274-L1280`
- `[L4 service]` `com.shy.db.service.impl.VoucherServiceImpl#recoverVoucherRecord(java.lang.Long,java.util.List,java.lang.Long)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L511-L539`
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584`
- `[L5 component]` `com.shy.db.service.support.FormFieldReadSupport#getFormAllFields(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L30-L39`
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#getFieldMap(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6504-L6507`（条件：`L1275 if (CommonUtil.collectionIsNotNull(answerList))`）
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#dealOptionCounter(java.util.Map,java.util.List,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4307-L4321`（条件：`L1275 if (CommonUtil.collectionIsNotNull(answerList))`）
- `[L5 service]` `com.shy.db.service.impl.VoucherServiceImpl#queryRecordByRequestId(java.lang.Long,java.util.List)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L541-L556`
