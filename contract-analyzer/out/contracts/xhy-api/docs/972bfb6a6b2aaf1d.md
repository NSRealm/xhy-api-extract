# `POST /admin/pay_notify/batchAuditOfflinePay` — 对公转账批量审核（最多100笔，保留原金额、凭证和备注）

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `972bfb6a6b2aaf1d` |
| 声明路径模板 | `/admin/pay_notify/batchAuditOfflinePay` |
| 解析后路径 | `/admin/pay_notify/batchAuditOfflinePay` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminPayNotifyController#batchAuditOfflinePay(java.lang.Integer,java.util.List,java.lang.Integer,java.lang.String,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminPayNotifyController.java#L684-L696` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：41） |

> Javadoc: 单条快捷操作也使用此入口；每笔独立审核，返回成功数量和逐笔失败原因。

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 80 | `paramInjection` | `param.request-sh-id` | 服务端从登录令牌主体向标注 @RequestShId 的 Integer 形参注入当前租户 shId，彻底忽略前端传入的 shId 参数；默认 required=true，无租户归属（未登录或平台身份 shId<=0/null）直接返回 426 拒绝。 |
| 80 | `paramInjection` | `param.request-user` | 服务端从登录会话自动向标注 @RequestUser 的 Long 形参注入当前用户 userId（调用方无需也不能通过请求参数伪造）；value=true 时要求已登录且已绑定用户，value=false 时游客默认注入 0L。 |
| 90 | `other` | `aop.log-info-init` | 在匹配控制器方法执行前将客户端 IP（IpUtil.getClientIp()）写入 SLF4J MDC 的 ip 键，方法结束（含异常）后清空整个线程 MDC；不拦截请求，不修改请求或响应。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 95 | `other` | `mybatis.datasource-rw-routing` | 在 xhy-api、xhy-super-admin、xhy-open-api 调用 com.shy..*.service.* 公有方法时，按 @DataSource 注解与方法名前缀自动将当前线程数据库查询路由到主库（WRITE）或只读从库（READ），调用结束或抛异常时清理 ThreadLocal；读接口若命中从库可能存在主从复制延迟。 |
| 100 | `idempotent` | `aop.idempotent` | 执行期间通过 Redis SETNX 实现并发互斥；抢锁失败立即拒绝，方法执行完毕（无论正常返回还是抛出异常）在 finally 中立即删除 Redis 锁键，不做完成后冷却窗口。 |
| 102 | `authorization` | `aop.admin-perm` | 校验管理端调用方是否具备目标按钮码/菜单路由权限，并强制校验/回填请求 query 参数与方法入参对象中的 Integer 类型 shId 为当前登录主体所属协会（平台账号/超管/技术支持除外）。 |
| 112 | `audit` | `aop.admin-operate-log` | 在业务执行前提取操作摘要并在 finally 中异步记录管理员操作日志（操作人、内容、shId、类型、客户端 IP）；全程异常吞掉并记日志，不会阻断请求也不会修改返回值。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `queryOrForm` | `notifyIds` | `java.util.List<java.lang.Integer>` | 是 | - |  |
| `queryOrForm` | `payStatus` | `java.lang.Integer` | 是 | - |  |
| `queryOrForm` | `tips` | `java.lang.String` | 否 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |
| `userId` | `auth.user` | 是 | `java.lang.Long` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（14 处） |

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
    },
    "data": {
      "type": "object",
      "properties": {
        "successCount": {
          "type": "integer"
        },
        "failCount": {
          "type": "integer"
        },
        "failMessages": {
          "type": "array",
          "items": {
            "type": [
              "string",
              "null"
            ]
          }
        }
      },
      "x-javaType": "com.shy.db.vo.OfflinePayAuditResultVo"
    }
  },
  "required": [
    "data",
    "errmsg",
    "errno"
  ],
  "additionalProperties": false
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端对公转账/现场支付批量审核接口（POST /admin/pay_notify/batchAuditOfflinePay）。需经管理端鉴权、@AdminPerm("tranBuss.audit")、@Idempotent(ttlSeconds=120) 与 @AdminOperateLog(OFFLINE_PAY_AUDIT) 拦截；校验 1~100 笔订单及目标状态（1/-3/-4）后，逐笔开启独立事务行锁查询 zp_pay_notify 并校验状态，按需更新 zp_pay_notify，确认到账（payStatus=1）时校验 xhy_global_config 凭证要求、执行 AbstractPayHandler 到账履约并写入 xhy_pay_log，驳回重填（payStatus=-4）提交后异步推送消息并按条件写入 xhy_user_message，最终返回成功数与逐笔失败原因。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（进入接口与服务方法后首先执行） | 接收 shId、notifyIds、payStatus、tips 与 userId，在 batchAuditOfflinePay 入口校验 shId 有效、notifyIds 为 1~100 笔且均为正整数、payStatus 属于 [1, -3, -4]、tips 长度不超过 100 字 | shId, notifyIds, payStatus, tips | 任一参数不合法时抛出 ValidateException(businessCode 447)，全部通过后对 notifyIds 去重进入逐笔循环 | `xhy-api/src/main/java/com/shy/admin/controller/AdminPayNotifyController.java#L690-695`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2328-2332` |
| 2 | 无条件（前置参数校验通过后，对去重后的每笔 notifyId 依次执行）；若 L2346 if (Objects.equals(notify.getPayStatus(), payStatus)) 成立则直接幂等返回 null | 为单笔 notifyId 开启独立 transactionTemplate 编程式事务，调用 payNotifyMapper.selectByIdForUpdate(notifyId) 对 zp_pay_notify 加行锁查询，并校验订单归属、未删除、支付方式（3 或 7）及可审核状态（0、-3、-4） | zp_pay_notify | 状态已一致则跳过修改并计入成功；前置校验失败则抛出 ValidateException 回滚当前笔事务并记录 failMessages | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2337-2355`, `xhy-biz/xhy-biz-order/src/main/resources/com/shy/db/dao/TkPayNotifyMapper.xml#L359-364` |
| 3 | 仅在 L2356 if (Objects.equals(payStatus, -4)) 时触发 | 更新 zp_pay_notify 状态为 -4（驳回重填）、设置 auditUserId 与 updateTime（若 tips 非空白则更新 tips），并返回该订单实体用于后续通知 | zp_pay_notify | 提交当前笔事务，将 zp_pay_notify 更新为驳回重填状态并返回 rejected 对象 | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2356-2365` |
| 4 | 仅在 !(Objects.equals(payStatus, -4)) 时触发（即 payStatus 为 1 或 -3）；其中 L2288 if (Integer.valueOf(1).equals(payStatus)) 时查询 xhy_global_config 校验凭证 | 调用 doOfflinePayAudit 校验未取消报名状态，并在确认到账时读取 xhy_global_config 校验支付凭证必填开关，随后保留原金额（totalFee 参数为 null）更新 zp_pay_notify 的状态、审核人与时间字段 | xhy_global_config, zp_pay_notify | 若校验不通过则抛出 ValidateException 回滚单笔事务；否则完成 zp_pay_notify 更新 | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2366-2368`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2274-2313`, `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberConfigReadSpiImpl.java#L18-29` |
| 5 | 仅在 !(Objects.equals(payStatus, -4)) 且 L2315 if (Integer.valueOf(1).equals(payStatus)) 时触发 | 通过 PayHandlerContext 获取对应 orderType 的 AbstractPayHandler 执行 doAfterOfflinePayRec 到账履约，并调用 createPayLog 生成序列 ID 后向 xhy_pay_log 插入支付流水记录 | AbstractPayHandler, xhy_pay_log | 完成订单到账后业务履约并落库支付流水 xhy_pay_log | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2315-2322`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/context/PayHandlerContext.java#L46-49`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L411-412`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2013-2039`, `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L100-125` |
| 6 | 无条件递增 successCount；异步推送仅在 L2372 if (rejected != null && rejected.getUserId() != null) 时触发；写 xhy_user_message 仅在 L151 if (messageType != null) 时触发；读 zp_wx_open_fans 仅在 L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...)) 时触发 | 单笔事务提交后递增 successCount，并异步调用 subscribeTemplateService.push 推送驳回重填通知，内部读取用户、协会、登录及微信/模板配置并在满足条件时写入 xhy_user_message | xhy_user, zp_chamber, zp_wx_mp_authorize, zp_wx_open_fans, zp_login, zp_subscribe_template, xhy_user_message | 完成单笔通知异步触发（通知异常仅记日志不影响审核成功计数），全部订单循环结束后返回 OfflinePayAuditResultVo（HTTP 200, businessCode 0） | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2370-2379`, `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L85-102`, `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46`, `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L28`, `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L50`, `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L63`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L42`, `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateConfigServiceImpl.java#L30`, `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ShortLinkServiceImpl.java#L36` |

### 5.2 副作用汇总

- **db_write** `zp_pay_notify`：对每笔待审核订单行锁后，在驳回重填（L2356 if (Objects.equals(payStatus,-4))）或确认到账/未到账分支调用 updateByPrimaryKeySelective 更新 zp_pay_notify 状态、审核人及时间字段（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2363`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2313`）
- **db_write** `xhy_pay_log`：仅在确认到账（L2315 if (Integer.valueOf(1).equals(payStatus))）时，调用 createPayLog 向 xhy_pay_log 插入一条已支付流水记录（status=1, type=1）（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2321`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2037`）
- **db_write** `xhy_user_message`：仅在驳回重填（L2372 if (rejected != null && rejected.getUserId() != null)）异步推送站内/订阅消息时，若 L151 if (messageType != null) 成立，则向 xhy_user_message 插入消息记录（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2372-2375`, `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164`）
- **cache_redis** `RedisUtil (Constants.MINA_TOKEN / Constants.REFUND_KEY)`：仅在驳回重填（L2372 if (rejected != null && rejected.getUserId() != null)）异步推送分支内，可能读写 Redis（Constants.MINA_TOKEN + appId）并触发邮件发送；另外 createPayLog 内存在 L2015 if (status == 0 && type == 2 && CollUtil.isNotEmpty(subjectIds)) 的 Redis 退款锁分支（本接口传参 status=1, type=1 不进入）（`xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L52`, `xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L78`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2015-2024`）

### 5.3 边界条件与异常分支

- 前置参数校验失败（shId 无效、notifyIds 为空或超过 100 笔、存在无效订单 ID、payStatus 不属于 [1,-3,-4]、tips 超过 100 字） → 直接抛出 ValidateException(HTTP 200, businessCode 447)，不进入逐笔处理循环（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2328-2332`）
- 单笔订单校验失败（订单不存在/不属于当前协会、已逻辑删除、非对公转账(3)或现场支付(7)、原状态不属于 [0,-3,-4]、已到账订单改状态、已取消报名确认到账、或开启 adminPayTicketMust 且金额>0 时缺少支付凭证） → 该笔订单事务回滚，ValidateException 被外层捕获并以 "订单 {id}：{msg}" 记入 failMessages，不影响其余订单处理（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2341-2344`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2352-2355`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2275-2277`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2282-2284`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2291-2295`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2380-2381`）
- 单笔订单原 payStatus 已等于目标 payStatus（if (Objects.equals(notify.getPayStatus(), payStatus))） → 幂等跳过，不重写入库或重复推送，计入 successCount（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2346-2348`）
- 单笔订单处理抛出非 ValidateException 运行时异常（包括 SequenceUtils 时钟回拨等） → 记录 error 日志并向 failMessages 追加 "订单 {id}：审核失败，请刷新核实后重试"，其余订单继续处理（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2382-2385`, `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L102-104`）
- 驳回重填通知发送异常（try-catch 捕获）或异步推送失败（如 user 不存在或 MailUtil 发送邮件失败） → 仅记录日志，不回滚已提交的审核结果，也不计入 failMessages（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2372-2379`, `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L96-100`, `xhy-common/src/main/java/com/shy/common/sms/MailUtil.java#L75`）

### 5.4 静态不可判定 / 待核实项

- 源码切片存在 SLICE_TRUNCATED（仅保留 24/41 个方法），AbstractPayHandler.doAfterOfflinePayRec 各订单类型的具体实现类及内部读写表情况、SubscribeTemplateServiceImpl.push(7参) 完整方法体以及 MailUtil/WxQrCodeUtil 的具体触发条件未完整展开。
- AdminPayNotifyController 声明的 @Idempotent(ttlSeconds=120) 未在切片中展开具体的 key 生成与并发拦截切面实现。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_pay_notify` | 无条件 | `payNotifyMapper.selectByIdForUpdate(notifyId)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2340` / XML `xhy-biz/xhy-biz-order/src/main/resources/com/shy/db/dao/TkPayNotifyMapper.xml#L359-364` |
| `write` (DML) | `zp_pay_notify` | L2356 if (Objects.equals(payStatus,-4)) | `payNotifyMapper.updateByPrimaryKeySelective(notify)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2363` |
| `write` (DML) | `zp_pay_notify` | 无条件 | `payNotifyMapper.updateByPrimaryKeySelective(notify)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2313` |
| `read` (SELECT) | `xhy_global_config` | L2288 if (Integer.valueOf(1).equals(payStatus)) | `xhyGlobalConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberConfigReadSpiImpl.java#L22` |
| `write` (DML) | `xhy_pay_log` | L2315 if (Integer.valueOf(1).equals(payStatus)) | `payLogMapper.insertSelective(payLog)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2037` |
| `write` (DML) | `xhy_user_message` | L151 if (messageType != null) | `userMessageMapper.insertSelective(message)` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164` |
| `read` (SELECT) | `xhy_user` | L2372 if (rejected != null && rejected.getUserId() != null) | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `zp_chamber` | L2372 if (rejected != null && rejected.getUserId() != null) | `tkChamberMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L28` |
| `read` (SELECT) | `zp_wx_mp_authorize` | L2372 if (rejected != null && rejected.getUserId() != null) | `zpWxMpAuthorizeMapper.selectOneByExample(example)` | `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L50` |
| `read` (SELECT) | `zp_wx_open_fans` | L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...) | `zpWxOpenFansMapper.selectOneByExample(example)` | `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L63` |
| `read` (SELECT) | `zp_login` | L2372 if (rejected != null && rejected.getUserId() != null) | `loginMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L42` |
| `read` (SELECT) | `zp_subscribe_template` | L2372 if (rejected != null && rejected.getUserId() != null) | `templateMapper.selectOneByExample(example)` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateConfigServiceImpl.java#L30` |
| `read` (SELECT) | `zp_chamber` | L2372 if (rejected != null && rejected.getUserId() != null) | `chamberMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ShortLinkServiceImpl.java#L36` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(shId == null \|\| shId <= 0,"请选择协会！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2328` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(CollUtil.isEmpty(notifyIds) \|\| notifyIds.size() > 100,"请选择 1 至 100 笔订单！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2329` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(notifyIds.stream().anyMatch(id -> id == null \|\| id <= 0),"订单 ID 有误！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2330` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!Arrays.asList(1,-3,-4).contains(payStatus),"不支持的审核状态！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2331` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(tips != null && tips.length() > 100,"驳回提示不能超过 100 字！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2332` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(notify == null \|\| !Objects.equals(notify.getShId(),shId),"订单不存在或不属于当前协会！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2341` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!Objects.equals(notify.getDeleted(),0),"订单已删除，不能审核！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2342` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!Objects.equals(notify.getPayType(),3) && !Objects.equals(notify.getPayType(),7),"仅支持对公转账或现场支付订单！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2343` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!Objects.equals(notify.getPayStatus(),0) && !Objects.equals(notify.getPayStatus(),-3) && !Objects.equals(notify.getPayStatus(),-4),"订单状态已变化，请刷...` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2352` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L2275 if (!Objects.equals(payStatus,1)) | `new ValidateException("订单已到账，不能修改支付状态！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2276` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(Integer.valueOf(1).equals(payStatus) && (Objects.equals(notify.getPayStatus(),-2) \|\| Objects.equals(notify.getDeleted(),1)),"用户已取消报名，无法确认到账！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2282` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L2288 if (Integer.valueOf(1).equals(payStatus)) | `AssertUtils.error(StringUtils.isBlank(payTicket) && notify.getTotalFee() != null && notify.getTotalFee().compareTo(BigDecimal.ZERO) > 0 && payTicketConfig != nu...` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2291` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L2017 if (redisUtil.hasKey(Constants.REFUND_KEY + subjectId)) | `new ValidateException("当前用户已经提交退款申请， 请勿重复提交")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2018` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L2372 if (rejected != null && rejected.getUserId() != null) | `new ValidateException("邮件发送失败!")` | `xhy-common/src/main/java/com/shy/common/sms/MailUtil.java#L75` |

- **事务/异步/数据源/缓存**：`@Async` (`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L85`), `@Transactional` (`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L411`), `@Async` (`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L91`)
- **事件 / Redis / MQ 交互**：`hasKey` (`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2017`); `set` (`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2023`); `hasKey` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L76`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L80`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L80`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L187`); `set` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L189`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L165`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/41 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminPayNotifyController#batchAuditOfflinePay(java.lang.Integer,java.util.List,java.lang.Integer,java.lang.String,java.lang.Long)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminPayNotifyController.java#L684-L696`
- `[L1 service]` `com.shy.db.service.impl.PayNotifyServiceImpl#batchAuditOfflinePay(java.lang.Integer,java.util.List,java.lang.Integer,java.lang.String,java.lang.Long)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2325-L2392`
- `[L2 service]` `com.shy.db.service.impl.PayNotifyServiceImpl#doOfflinePayAudit(com.shy.db.entity.TkPayNotify,java.lang.Integer,java.lang.String,java.lang.String,java.lang.String,java.math.BigDecimal,java.lang.Long)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2269-L2323`
- `[L2 service]` `com.shy.db.service.impl.SubscribeTemplateServiceImpl#push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L84-L88`（条件：`L2372 if (rejected != null && rejected.getUserId() != null)`）
- `[L3 service]` `com.shy.db.chamber.spi.ChamberConfigReadSpiImpl#getGlobalConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberConfigReadSpiImpl.java#L17-L29`（条件：`L2288 if (Integer.valueOf(1).equals(payStatus))`）
- `[L3 component]` `com.shy.db.pay.context.PayHandlerContext#getPayHandler(int)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/context/PayHandlerContext.java#L46-L49`（条件：`L2315 if (Integer.valueOf(1).equals(payStatus))`）
- `[L3 other]` `com.shy.db.pay.handler.AbstractPayHandler#doAfterOfflinePayRec(com.shy.db.entity.TkPayNotify)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L408-L412`（条件：`L2315 if (Integer.valueOf(1).equals(payStatus))`）
- `[L3 service]` `com.shy.db.service.impl.PayNotifyServiceImpl#createPayLog(java.lang.Integer,java.lang.Integer,java.math.BigDecimal,java.util.List,int,int)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2012-L2039`（条件：`L2315 if (Integer.valueOf(1).equals(payStatus))`）
- `[L3 service]` `com.shy.db.service.impl.SubscribeTemplateServiceImpl#push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum,com.shy.common.enums.SmsSendSourceEnum)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L90-L102`（条件：`L2372 if (rejected != null && rejected.getUserId() != null)`）
- `[L4 other]` `com.shy.common.util.RedisUtil#hasKey(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L68-L82`（条件：`L2015 if (status == 0 && type == 2 && CollUtil.isNotEmpty(subjectIds))`）
- `[L4 other]` `com.shy.common.util.RedisUtil#set(java.lang.String,java.lang.Object,long)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L176-L198`（条件：`L2015 if (status == 0 && type == 2 && CollUtil.isNotEmpty(subjectIds))`）
- `[L4 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`（条件：`L2315 if (Integer.valueOf(1).equals(payStatus))`）
- `[L4 service]` `com.shy.db.service.impl.UserServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116`（条件：`L2372 if (rejected != null && rejected.getUserId() != null)`）
- `[L4 service]` `com.shy.db.service.impl.SubscribeTemplateServiceImpl#push(java.lang.Integer,com.shy.db.entity.XhyUser,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum,com.shy.common.enums.SmsSendSourceEnum)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L108-L171`（条件：`L2372 if (rejected != null && rejected.getUserId() != null)`）
- `[L5 other]` `com.shy.common.util.RedisUtil#set(java.lang.String,java.lang.Object)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L156-L174`（条件：`L186 else !(time > 0)`）
- `[L5 other]` `com.shy.common.util.SequenceUtils#getNowTime()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171`（条件：`L2315 if (Integer.valueOf(1).equals(payStatus))`）
- `[L5 other]` `com.shy.common.util.SequenceUtils#getNextMill()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167`（条件：`L110 if (sequence == 0L)`）
- `[L5 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47`（条件：`L2372 if (rejected != null && rejected.getUserId() != null)`）
- `[L5 service]` `com.shy.db.chamber.spi.ChamberReadSpiImpl#getById(java.lang.Integer)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L23-L35`（条件：`L2372 if (rejected != null && rejected.getUserId() != null)`）
- `[L5 service]` `com.shy.db.thirdparty.spi.WxOpenReadSpiImpl#getMpAppIdByShId(java.lang.Integer,int)` → `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L39-L52`（条件：`L2372 if (rejected != null && rejected.getUserId() != null)`）
- `[L5 service]` `com.shy.db.member.spi.LoginReadSpiImpl#getByUserId(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/LoginReadSpiImpl.java#L32-L35`（条件：`L2372 if (rejected != null && rejected.getUserId() != null)`）
- `[L5 service]` `com.shy.db.thirdparty.spi.WxOpenReadSpiImpl#getMpOpenIdByUnionId(java.lang.String,java.lang.String)` → `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L54-L65`（条件：`L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...)`）
- `[L5 service]` `com.shy.db.thirdparty.spi.WxOpenReadSpiImpl#getMpTemplateId(java.lang.String,java.lang.String)` → `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L82-L101`（条件：`L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...)`）
- `[L5 service]` `com.shy.db.service.impl.SubscribeTemplateServiceImpl#getTemplateIdByScenarioId(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L173-L176`（条件：`L2372 if (rejected != null && rejected.getUserId() != null)`）
