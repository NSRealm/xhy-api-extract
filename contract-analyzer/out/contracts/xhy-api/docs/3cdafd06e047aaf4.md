# `POST /admin/receiptMessage/create` — 创建回执消息

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `3cdafd06e047aaf4` |
| 声明路径模板 | `/admin/receiptMessage/create` |
| 解析后路径 | `/admin/receiptMessage/create` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminReceiptMessageController#create(com.shy.db.entity.ZpReceiptMessage,com.shy.common.auth.entity.XhyPrincipal)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminReceiptMessageController.java#L63-L70` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：5） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 80 | `paramInjection` | `param.login-info` | 服务端向标注 @LoginInfo 的 XhyPrincipal 形参注入完整登录主体（含 id、shId、username、mobile、adminBranch、isAdmin、userId、memberId、offerId、companyId、isMember、principalType[1=ADMIN/2=USER/3=LOGIN/5=COMPANY]），调用方无需传参；正常非白名单接口未登录由安全链拦 401。 |
| 80 | `bodyRewrite` | `tenant.body-sh-id-rewrite` | 在 com.shy.admin.controller 与 com.shy.minaAdmin.controller 下，对实现 TenantShIdBody 的非空 @RequestBody 对象（未标 @KeepBodyShId），于参数校验前强制调用 setShId(AuthContext.current().requireShId()) 用当前登录租户覆盖请求体中的 shId；调用方传入的 shId 将被忽略，无租户登录态（含平台/超管身份 shId<=0/null）直接返回 426。 改写字段: `shId` |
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
| `body` | `message` | `com.shy.db.entity.ZpReceiptMessage` | 是 | - |  |

#### 请求对象展开：`message` (`com.shy.db.entity.ZpReceiptMessage`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `id` | `java.lang.Long` | 是 | NotNull |  |
| `shId` | `java.lang.Integer` | 否 | - |  |
| `branchId` | `java.lang.Integer` | 否 | - | 发送机构：发送人所属分支机构 id，0 = 本会（总会）。只由服务端按登录身份写入，不接收前端传值（见 ReceiptMessageServiceImpl 的 insert/update 重载）。 |
| `title` | `java.lang.String` | 是 | NotBlank | 回执标题 |
| `contentId` | `java.lang.Long` | 否 | - | 回执消息内容 |
| `contentUrl` | `java.lang.String` | 否 | - | cos文章链接 |
| `linkId` | `java.lang.Long` | 否 | - |  |
| `attachment` | `java.lang.String` | 否 | - |  |
| `paramId` | `java.lang.Long` | 否 | - |  |
| `paramCode` | `java.lang.String` | 否 | - |  |
| `officialLetterTemplate` | `java.lang.String` | 否 | - |  |
| `sendTime` | `java.util.Date` | 否 | - | 是否已发送 |
| `type` | `java.lang.Integer` | 否 | - | 同SystemMessageTypeEnum |
| `sendType` | `java.lang.Integer` | 否 | - |  |
| `confirmType` | `java.lang.Integer` | 否 | - | 回执需要处理的状态  2需要表决 1确认收到 3需要回复 |
| `receiptUsers` | `java.lang.String` | 否 | - | 回执消息发送至 |
| `deleted` | `java.lang.Boolean` | 否 | - |  |
| `createTime` | `java.util.Date` | 否 | - |  |
| `updateTime` | `java.util.Date` | 否 | - |  |
| `content` | `java.lang.String` | 否 | - |  |
| `readCount` | `java.lang.Integer` | 否 | - |  |
| `sendCount` | `java.lang.Integer` | 否 | - |  |
| `username` | `java.lang.String` | 否 | - |  |
| `dealTime` | `java.util.Date` | 否 | - |  |
| `smsContent` | `java.lang.String` | 否 | - |  |
| `msgId` | `java.lang.Long` | 否 | - |  |
| `readStatus` | `java.lang.Integer` | 否 | - |  |
| `canDeal` | `java.lang.Integer` | 否 | - |  |
| `reply` | `java.lang.String` | 否 | - |  |
| `pagePath` | `java.lang.String` | 否 | - |  |
| `questionnaireId` | `java.lang.Integer` | 否 | - | 回执需要处理的状态  2需要表决 1确认收到 3需要回复  3.0.9可删除 |
| `receiptUserList` | `java.util.List<com.shy.db.dto.ReceiptUserDto>` | 否 | - |  |
| `receiptUserList[].memberId` | `java.lang.Long` | 否 | - |  |
| `receiptUserList[].userIds` | `java.util.List<java.lang.Long>` | 否 | - |  |
| `receiptSendUserVOList` | `java.util.List<com.shy.db.vo.ReceiptSendUserVO>` | 否 | - |  |
| `receiptSendUserVOList[].memberId` | `java.lang.Long` | 否 | - |  |
| `receiptSendUserVOList[].offerId` | `java.lang.Long` | 否 | - |  |
| `receiptSendUserVOList[].userId` | `java.lang.Long` | 否 | - |  |
| `receiptSendUserVOList[].companyName` | `java.lang.String` | 否 | - |  |
| `receiptSendUserVOList[].jobName` | `java.lang.String` | 否 | - |  |
| `receiptSendUserVOList[].memberType` | `java.lang.Integer` | 否 | - |  |
| `receiptSendUserVOList[].userType` | `java.lang.Integer` | 否 | - |  |
| `receiptSendUserVOList[].expireTime` | `java.util.Date` | 否 | - |  |
| `receiptSendUserVOList[].memberUsers` | `java.util.List<com.shy.common.bo.UserBo>` | 否 | - |  |
| `receiptSendUserVOList[].memberUsers[].id` | `java.lang.Long` | 否 | - |  |
| `receiptSendUserVOList[].memberUsers[].shId` | `java.lang.Integer` | 否 | - |  |
| `receiptSendUserVOList[].memberUsers[].companyId` | `java.lang.Long` | 否 | - | 单位id |
| `receiptSendUserVOList[].memberUsers[].username` | `java.lang.String` | 否 | - | 用户名称 |
| `receiptSendUserVOList[].memberUsers[].password` | `java.lang.String` | 否 | - | 用户密码 |
| `receiptSendUserVOList[].memberUsers[].englishName` | `java.lang.String` | 否 | - | 英文名 |
| `receiptSendUserVOList[].memberUsers[].firstLetter` | `java.lang.String` | 否 | - |  |
| `receiptSendUserVOList[].memberUsers[].mobile` | `java.lang.String` | 否 | - | 用户手机号码 |
| `receiptSendUserVOList[].memberUsers[].mobileAreaCode` | `java.lang.String` | 否 | - | 手机号码区号 |
| `receiptSendUserVOList[].memberUsers[].mobilePrivate` | `java.lang.Integer` | 否 | - | 手机号是否可见 |
| `receiptSendUserVOList[].memberUsers[].companyName` | `java.lang.String` | 否 | - | 企业名称 |
| `receiptSendUserVOList[].memberUsers[].companyJob` | `java.lang.String` | 否 | - | 企业职务 |
| `receiptSendUserVOList[].memberUsers[].gender` | `java.lang.String` | 否 | - | 性別 0未知 1男 2女 |
| `receiptSendUserVOList[].memberUsers[].telephone` | `java.lang.String` | 否 | - |  |
| `receiptSendUserVOList[].memberUsers[].fax` | `java.lang.String` | 否 | - |  |
| `receiptSendUserVOList[].memberUsers[].email` | `java.lang.String` | 否 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `principal` | `auth.loginInfo` | 是 | `com.shy.common.auth.entity.XhyPrincipal` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 参数绑定或 @Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |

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
      "type": [
        "string",
        "null"
      ],
      "x-javaType": "java.lang.Long",
      "x-jacksonRule": "CustomLongSerializer"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：创建回执消息接口（管理端 POST /admin/receiptMessage/create）：需 admin 鉴权（Bearer 会话、/admin 主体类型、签名拦截、开发环境内网免登），并通过 @LoginInfo 注入 XhyPrincipal、由 TenantBodyShIdAdvice 用登录租户覆盖请求体 shId。服务层在 @Transactional insert 中填充时间与雪花 ID、按登录身份分支机构 branchId、可选序列化 receiptUserList，最后 insertSelective 写入 zp_receipt_message 并返回新消息 ID。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（进入接口后执行） | 接收 @RequestBody @Validated(Valid.Create.class) ZpReceiptMessage；@LoginInfo 注入 XhyPrincipal，请求体 shId 被 TenantBodyShIdAdvice 覆盖为登录租户，发送机构不接受前端传值 | AdminReceiptMessageController#create | 上下文缺失映射业务码 426；参数/校验失败由全局异常处理器映射；校验通过继续 | `xhy-api/src/main/java/com/shy/admin/controller/AdminReceiptMessageController.java#L65-L68`, `xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L24-L28` |
| 2 | 无条件（进入 @Transactional insert 后执行） | 设置 createTime/updateTime 为当前时间，并调用 SequenceUtils.getLongSequence() 生成 ID 赋给 message.setId(...) | SequenceUtils.getLongSequence | 正常返回 long 型 ID；时钟回拨（nowTime < lastStamp）时抛 RuntimeException | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L169-L171`, `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L100-L103` |
| 3 | 无条件（ID 生成后执行） | 根据 principal.getAdminBranch() 设置 branchId：大于 0 记本分支机构，否则记 0（总会），不接收前端传值 | ZpReceiptMessage.branchId | 发送机构由登录身份决定 | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L172-L173` |
| 4 | 仅在 L175 if (receiptUserList != null && !receiptUserList.isEmpty()) 成立时触发 | 通过 JSON.toJSONString(receiptUserList) 把接收人列表序列化后写入 message.receiptUsers，否则保留请求原值 | ZpReceiptMessage.receiptUsers | receiptUsers 落库为 JSON 字符串 | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L174-L178` |
| 5 | 无条件（前序字段填充完成后执行） | 执行 receiptMessageMapper.insertSelective(message) 将回执消息插入 zp_receipt_message | zp_receipt_message | 插入成功；方法返回 void，事务提交后生效 | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L179` |
| 6 | 无条件（插入完成后执行） | 控制器读取 message.getId()，通过 ResponseUtil.ok(message.getId()) 返回新消息 ID | ResponseUtil.ok | HTTP 200、业务码 0，data 为新建消息 ID | `xhy-api/src/main/java/com/shy/admin/controller/AdminReceiptMessageController.java#L68-L69`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **db_write** `zp_receipt_message`：insertSelective 插入一条回执消息（含雪花 ID、createTime/updateTime、branchId、receiptUsers JSON）（`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L179`）
- **transaction** `ReceiptMessageServiceImpl.insert`：@Transactional(rollbackFor=Exception.class) 事务边界，插入失败整体回滚（`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L167`）

### 5.3 边界条件与异常分支

- @LoginInfo 上下文注入缺失（XhyPrincipal 无法解析） → 返回 HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- SequenceUtils 检测到时钟回拨（nowTime < lastStamp） → 抛出 RuntimeException("Clock moved backwards. Refusing to generate id")，digest 标注 HTTP 200，未给出具体业务码（`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L102-L103`）
- 请求体 receiptUserList 为空或未传 → 不覆写 receiptUsers，仍插入消息并正常返回消息 ID（HTTP 200、业务码 0）（`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L174-L179`）

### 5.4 静态不可判定 / 待核实项

- ZpReceiptMessage 的实体字段与 insertSelective 实际生成的 SQL 列未在 digest 中展开。
- RuntimeException 经全局异常处理器映射的具体业务码未在 digest 中给出。
- TenantBodyShIdAdvice 覆盖 body.shId 时是否受 @KeepBodyShId 标注影响未在切片中展示。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `zp_receipt_message` | 无条件 | `receiptMessageMapper.insertSelective(message)` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L179` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L167`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminReceiptMessageController#create(com.shy.db.entity.ZpReceiptMessage,com.shy.common.auth.entity.XhyPrincipal)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminReceiptMessageController.java#L63-L70`
- `[L1 service]` `com.shy.db.service.impl.ReceiptMessageServiceImpl#insert(com.shy.db.entity.ZpReceiptMessage,java.lang.Integer)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L166-L180`
- `[L2 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`
- `[L3 other]` `com.shy.common.util.SequenceUtils#getNowTime()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171`
- `[L3 other]` `com.shy.common.util.SequenceUtils#getNextMill()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167`（条件：`L110 if (sequence == 0L)`）
