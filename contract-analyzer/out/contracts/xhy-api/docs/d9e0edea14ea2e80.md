# `POST /mina/wx/signUp/companyPre/reject` — 单位管理员拒绝预报名

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `d9e0edea14ea2e80` |
| 声明路径模板 | `/${minaCp.name}/wx/signUp/companyPre/reject` |
| 解析后路径 | `/mina/wx/signUp/companyPre/reject` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxSignUpController#rejectCompanyPre(com.shy.db.dto.CompanyPreRejectDto,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxSignUpController.java#L296-L301` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：43） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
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
| `body` | `dto` | `com.shy.db.dto.CompanyPreRejectDto` | 是 | - |  |

#### 请求对象展开：`dto` (`com.shy.db.dto.CompanyPreRejectDto`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `preId` | `java.lang.Long` | 是 | NotNull |  |
| `rejectReason` | `java.lang.String` | 是 | NotBlank |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `userId` | `auth.user` | 是 | `java.lang.Long` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 参数绑定或 @Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：POST /mina/wx/signUp/companyPre/reject，单位管理员拒绝预报名；/mina/** 匿名准入但需 Bearer/旧版令牌会话，@RequestUser 注入操作人，请求签名与请求体缓存等横切规则生效。服务在 @Transactional 中加锁读预报名、校验报名信息与单位管理员身份及 PENDING 状态，条件更新预报名为 REJECTED 并把报名用户置 CANCEL，退回代金券占用，source==0 时异步推送审核未通过通知并写用户消息。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | requestPreMapper.selectByIdForUpdate(dto.getPreId()) 加锁读取 xhy_sign_up_request_pre 预报名记录 | xhy_sign_up_request_pre | 得到预报名记录（或 null），进入存在性校验 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L421` |
| 2 | 无条件（读取预报名记录后执行） | 校验 pre == null \|\| Boolean.TRUE.equals(pre.getDeleted())，命中则抛 ValidateException 中断 | xhy_sign_up_request_pre | 命中时返回业务码 447“预报名记录不存在！”，否则继续 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L422-L423` |
| 3 | 无条件（读取预报名记录后执行） | signUpInfoService.getSignUpInfoById(pre.getSuId()) 调 signUpInfoMapper.selectByPrimaryKey 读取 xhy_sign_up_info，signUpInfo 为 null 时抛 ValidateException | xhy_sign_up_info | 无报名信息时返回业务码 447“报名信息不存在！”，否则继续 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L61`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L427` |
| 4 | 无条件（读取预报名记录后执行） | assertCompanyAdmin 调 memberCompanyQueryService.getAdminIds 读 xhy_member 与 xhy_company，校验 adminIds.contains(adminUserId) 与单位 shId 归属 | xhy_member, xhy_company | 非管理员返回 447“无操作权限！”；单位不存在或归属不符返回 447“单位不存在！” | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L459-L460`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L593-L598` |
| 5 | 无条件（前置校验通过后执行） | 校验 pre.getStatus() 必须等于 RequestPreStatusEnum.PENDING.getStatus() | xhy_sign_up_request_pre | 状态非 PENDING 时返回业务码 447“当前状态不可拒绝！” | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L430-L431` |
| 6 | 无条件（前置校验通过后执行） | requestPreMapper.updateStatusByIdAndStatus(pre.getId(),PENDING,REJECTED,null,dto.getRejectReason(),adminUserId,now,now) 更新 xhy_sign_up_request_pre 状态与拒绝信息 | xhy_sign_up_request_pre | 影响行数 != 1 时返回业务码 447“预报名状态已变化，请刷新后重试！” | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L434`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L438` |
| 7 | 无条件（预报名状态更新成功后执行） | signUpUserMapper.updateByPrimaryKeySelective(updateUser) 将 xhy_sign_up_user 的 registrationStatus 置为 RegistrationStatusEnum.CANCEL | xhy_sign_up_user | 预报名关联的报名用户状态标记为取消 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L445` |
| 8 | 无条件（报名用户状态更新后执行） | voucherSpi.releaseVoucherBySignUsers 内先用 voucherRecordMapper.selectByExample 读 xhy_voucher_record，再用 updateByExampleSelective 把 USED 占用记录 CAS 更新为 CANCELLED | xhy_voucher_record | 更新成功才继续退券，更新行数 != 1 的记录被 continue 跳过 | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L451`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L466` |
| 9 | 仅在 L470 if (recoverNum > 0 && record.getVoucherId() != null) 成立时触发 | recoverVoucherQuantity 调 voucherMapper.recoverVoucherQuantity(voucherId,recoverNum) 恢复 xhy_voucher 可使用数量 | xhy_voucher | 占用次数回补到代金券余量 | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L594` |
| 10 | 仅在 L449 if (pre.getSource() != null && pre.getSource() == 0) 成立时触发 | 组装 VarReplaceBo（auditResult=未通过）并调 subscribeTemplateService.push 异步通知；push 内 userMessageMapper.insertSelective(message) 写 xhy_user_message | xhy_user_message | @Async 异步投递系统消息/订阅模板通知，失败不阻断拒绝主流程 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L455`, `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164` |

### 5.2 副作用汇总

- **db_write** `xhy_sign_up_request_pre`：requestPreMapper.updateStatusByIdAndStatus 条件更新 PENDING→REJECTED 并写拒绝原因/操作人/时间（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L434`）
- **db_write** `xhy_sign_up_user`：signUpUserMapper.updateByPrimaryKeySelective 置 registrationStatus=CANCEL（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L445`）
- **db_write** `xhy_voucher_record`：voucherRecordMapper.updateByExampleSelective 将 USED 记录 CAS 更新为 CANCELLED（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L466`）
- **db_write** `xhy_voucher`：voucherMapper.recoverVoucherQuantity 恢复券数量（仅在 L470 if (recoverNum > 0 && record.getVoucherId() != null) 成立时触发）（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L594`）
- **db_write** `xhy_user_message`：userMessageMapper.insertSelective 写用户消息（仅在 L151 if (messageType != null) 成立时触发）（`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164`）
- **transaction** `SignUpRequestPreServiceImpl.rejectCompanyPre / VoucherServiceImpl.releaseVoucherBySignUsers`：@Transactional(rollbackFor=Exception.class) 事务边界，拒绝状态与退券操作同事务提交（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L419`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L441`）
- **other** `subscribeTemplateService.push(@Async)`：source==0 时异步推送审核未通过通知（@Async 独立线程，不参与主事务）（`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L85`）
- **redis** `Redis（Constants.MINA_TOKEN 等）`：通知/二维码链路仅在 L449 if (pre.getSource() != null && pre.getSource() == 0) 成立时触发：读取 MINA_TOKEN 缓存，time>0 时 set(key,value,7000) 否则 set(key,value)（`xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L52`, `xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L78`）

### 5.3 边界条件与异常分支

- 预报名记录为 null 或已逻辑删除（pre == null || TRUE.equals(pre.getDeleted())） → 返回 HTTP 200、业务码 447，提示“预报名记录不存在！”（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L423`）
- 报名信息 signUpInfo 为 null → 返回 HTTP 200、业务码 447，提示“报名信息不存在！”（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L427`）
- 当前用户不在单位管理员列表（!adminIds.contains(adminUserId)） → 返回 HTTP 200、业务码 447，提示“无操作权限！”（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L594`）
- 单位不存在或单位 shId 与预报名记录不一致 → 返回 HTTP 200、业务码 447，提示“单位不存在！”（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L598`）
- 预报名状态不是 PENDING → 返回 HTTP 200、业务码 447，提示“当前状态不可拒绝！”（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L431`）
- updateStatusByIdAndStatus 影响行数 != 1（并发下状态已变化） → 返回 HTTP 200、业务码 447，提示“预报名状态已变化，请刷新后重试！”（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L438`）
- @RequestUser 上下文注入缺失（如 NoAuthorityException） → 返回 HTTP 200、业务码 426（全局异常处理器统一包装）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- source==0 通知链路内邮件发送失败（L449 分支下） → 抛出 HTTP 200、业务码 447“邮件发送失败!”，异常发生在 @Async 通知线程（`xhy-common/src/main/java/com/shy/common/sms/MailUtil.java#L75`）

### 5.4 静态不可判定 / 待核实项

- updateStatusByIdAndStatus 使用 if/set 动态 SQL，未提供字段以 null 跳过，实际写入列依赖运行时参数。
- 通知链路下层方法被截断（WxOpenReadSpiImpl、CompositeNoticeHandler.notice、resolveNoticeLink 等），模板与授权配置分支无法静态确认。
- zp_login、zp_chamber、zp_subscribe_template、zp_wx_mp_authorize、zp_wx_open_fans 仅在 source==0 通知链路内读取，是否执行取决于模板与授权数据。
- releaseVoucherBySignUsers 对券记录做 CAS 更新，并发下更新行数 != 1 会 continue，券余量是否最终恢复取决于并发状态。
- Redis 键前缀与 TTL（Constants.MINA_TOKEN、7000ms）取自源码常量，运行时实际配置未静态确认。
- selectByIdForUpdate 的行锁语义依赖数据库与事务隔离级别，XML 动态 SQL 明细未完全展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_sign_up_request_pre` | 无条件 | `requestPreMapper.selectByIdForUpdate(dto.getPreId())` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L421` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpRequestPreMapper.xml#L60-66` |
| `write` (UPDATE) | `xhy_sign_up_request_pre` | 无条件 | `requestPreMapper.updateStatusByIdAndStatus(pre.getId(),RequestPreStatusEnum.PENDING.getStatus(),RequestPreStatusEnum.REJECTED.getStatus(),nu...` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L434` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpRequestPreMapper.xml#L80-101` |
| `write` (DML) | `xhy_sign_up_user` | 无条件 | `signUpUserMapper.updateByPrimaryKeySelective(updateUser)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L445` |
| `read` (SELECT) | `xhy_sign_up_info` | 无条件 | `signUpInfoMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L61` |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberUserMapper.getUsersByCompanyId(shId,companyId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L459` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L262-278` |
| `read` (SELECT) | `xhy_company` | 无条件 | `companyMapper.selectByPrimaryKey(companyId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L460` |
| `read` (SELECT) | `xhy_voucher_record` | 无条件 | `voucherRecordMapper.selectByExample(example)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L451` |
| `write` (DML) | `xhy_voucher_record` | 无条件 | `voucherRecordMapper.updateByExampleSelective(update,cas)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L466` |
| `write` (UPDATE) | `xhy_voucher` | L470 if (recoverNum > 0 && record.getVoucherId() != null) | `voucherMapper.recoverVoucherQuantity(voucherId,recoverNum)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L594` / XML `xhy-biz/xhy-biz-order/src/main/resources/com/shy/db/dao/XhyVoucherMapper.xml#L61-67` |
| `write` (DML) | `xhy_user_message` | L151 if (messageType != null) | `userMessageMapper.insertSelective(message)` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164` |
| `read` (SELECT) | `xhy_user` | L449 if (pre.getSource() != null && pre.getSource() == 0) | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `zp_chamber` | L449 if (pre.getSource() != null && pre.getSource() == 0) | `tkChamberMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L28` |
| `read` (SELECT) | `zp_wx_mp_authorize` | L449 if (pre.getSource() != null && pre.getSource() == 0) | `zpWxMpAuthorizeMapper.selectOneByExample(example)` | `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L50` |
| `read` (SELECT) | `zp_wx_open_fans` | L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...) | `zpWxOpenFansMapper.selectOneByExample(example)` | `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L63` |
| `read` (SELECT) | `zp_login` | L449 if (pre.getSource() != null && pre.getSource() == 0) | `loginMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L42` |
| `read` (SELECT) | `zp_subscribe_template` | L449 if (pre.getSource() != null && pre.getSource() == 0) | `templateMapper.selectOneByExample(example)` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateConfigServiceImpl.java#L30` |
| `read` (SELECT) | `zp_chamber` | L449 if (pre.getSource() != null && pre.getSource() == 0) | `chamberMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ShortLinkServiceImpl.java#L36` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L422 if (pre == null \|\| Boolean.TRUE.equals(pre.getDeleted())) | `new ValidateException("预报名记录不存在！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L423` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L426 if (signUpInfo == null) | `new ValidateException("报名信息不存在！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L427` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L430 if (!Objects.equals(pre.getStatus(),RequestPreStatusEnum.PENDING.getStatus())) | `new ValidateException("当前状态不可拒绝！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L431` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L437 if (updated != 1) | `new ValidateException("预报名状态已变化，请刷新后重试！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L438` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L593 if (!adminIds.contains(adminUserId)) | `new ValidateException("无操作权限！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L594` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L597 if (adminCompany == null \|\| !Objects.equals(adminCompany.getShId(),shId)) | `new ValidateException("单位不存在！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L598` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L449 if (pre.getSource() != null && pre.getSource() == 0) | `new ValidateException("邮件发送失败!")` | `xhy-common/src/main/java/com/shy/common/sms/MailUtil.java#L75` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L419`), `@Async` (`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L85`), `@Transactional` (`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L441`), `@Async` (`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L91`)
- **事件 / Redis / MQ 交互**：`get` (`xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L52`); `set` (`xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L78`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L187`); `set` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L189`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L165`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/43 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxSignUpController#rejectCompanyPre(com.shy.db.dto.CompanyPreRejectDto,java.lang.Long)` → `xhy-api/src/main/java/com/shy/wx/controller/WxSignUpController.java#L296-L301`
- `[L1 service]` `com.shy.db.service.impl.SignUpRequestPreServiceImpl#rejectCompanyPre(com.shy.db.dto.CompanyPreRejectDto,java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L418-L457`
- `[L2 service]` `com.shy.db.service.impl.SignUpInfoServiceImpl#getSignUpInfoById(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L59-L62`
- `[L2 service]` `com.shy.db.service.impl.SignUpRequestPreServiceImpl#assertCompanyAdmin(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L591-L601`
- `[L2 component]` `com.shy.db.spi.order.VoucherSpiImpl#releaseVoucherBySignUsers(java.util.List,java.lang.Long)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/spi/order/VoucherSpiImpl.java#L55-L58`
- `[L2 service]` `com.shy.db.service.impl.SubscribeTemplateServiceImpl#push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L84-L88`（条件：`L449 if (pre.getSource() != null && pre.getSource() == 0)`）
- `[L3 service]` `com.shy.db.service.impl.CompanyQueryServiceImpl#getAdminIds(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L457-L465`
- `[L3 service]` `com.shy.db.service.impl.CompanyServiceImpl#findById(java.lang.Long,boolean)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L28-L31`
- `[L3 service]` `com.shy.db.service.impl.VoucherServiceImpl#releaseVoucherBySignUsers(java.util.List,java.lang.Long)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L437-L474`
- `[L3 service]` `com.shy.db.service.impl.SubscribeTemplateServiceImpl#push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum,com.shy.common.enums.SmsSendSourceEnum)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L90-L102`（条件：`L449 if (pre.getSource() != null && pre.getSource() == 0)`）
- `[L4 service]` `com.shy.db.service.CompanyQueryService#findById(java.lang.Long,boolean)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/CompanyQueryService.java#L24-L24`
- `[L4 service]` `com.shy.db.service.impl.VoucherServiceImpl#recoverVoucherQuantity(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L590-L595`（条件：`L470 if (recoverNum > 0 && record.getVoucherId() != null)`）
- `[L4 service]` `com.shy.db.service.impl.UserServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116`（条件：`L449 if (pre.getSource() != null && pre.getSource() == 0)`）
- `[L4 service]` `com.shy.db.service.impl.SubscribeTemplateServiceImpl#push(java.lang.Integer,com.shy.db.entity.XhyUser,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum,com.shy.common.enums.SmsSendSourceEnum)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L108-L171`（条件：`L449 if (pre.getSource() != null && pre.getSource() == 0)`）
- `[L5 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47`（条件：`L449 if (pre.getSource() != null && pre.getSource() == 0)`）
- `[L5 service]` `com.shy.db.chamber.spi.ChamberReadSpiImpl#getById(java.lang.Integer)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L23-L35`（条件：`L449 if (pre.getSource() != null && pre.getSource() == 0)`）
- `[L5 service]` `com.shy.db.thirdparty.spi.WxOpenReadSpiImpl#getMpAppIdByShId(java.lang.Integer,int)` → `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L39-L52`（条件：`L449 if (pre.getSource() != null && pre.getSource() == 0)`）
- `[L5 service]` `com.shy.db.member.spi.LoginReadSpiImpl#getByUserId(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/LoginReadSpiImpl.java#L32-L35`（条件：`L449 if (pre.getSource() != null && pre.getSource() == 0)`）
- `[L5 service]` `com.shy.db.thirdparty.spi.WxOpenReadSpiImpl#getMpOpenIdByUnionId(java.lang.String,java.lang.String)` → `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L54-L65`（条件：`L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...)`）
- `[L5 service]` `com.shy.db.thirdparty.spi.WxOpenReadSpiImpl#getMpTemplateId(java.lang.String,java.lang.String)` → `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L82-L101`（条件：`L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...)`）
- `[L5 service]` `com.shy.db.service.impl.SubscribeTemplateServiceImpl#getTemplateIdByScenarioId(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L173-L176`（条件：`L449 if (pre.getSource() != null && pre.getSource() == 0)`）
- `[L5 service]` `com.shy.db.service.impl.SubscribeTemplateServiceImpl#resolveNoticeLink(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L292-L298`（条件：`L449 if (pre.getSource() != null && pre.getSource() == 0)`）
- `[L5 component]` `com.shy.db.notice.handler.CompositeNoticeHandler#notice(com.shy.db.notice.NoticeParam)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/notice/handler/CompositeNoticeHandler.java#L52-L68`（条件：`L449 if (pre.getSource() != null && pre.getSource() == 0)`）
- `[L5 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`（条件：`L151 if (messageType != null)`）
