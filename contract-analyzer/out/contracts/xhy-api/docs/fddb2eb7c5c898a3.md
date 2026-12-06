# `POST /qr/qrStatus/{ticket}` — qrStatus

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `fddb2eb7c5c898a3` |
| 声明路径模板 | `/qr/qrStatus/{ticket}` |
| 解析后路径 | `/qr/qrStatus/{ticket}` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.shy.qr.controller.AdminQrController#qrStatus(java.lang.String,java.lang.String)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/qr/controller/AdminQrController.java#L46-L52` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：50） |

> Javadoc: 轮询用户扫码状态（旧 console）：无 pollSecret，保留旧消费语义。

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 1 | `authentication` | `auth.ignore-path` | 命中白名单的请求不进入 Spring Security 过滤链，不需要 Authorization，也不做管理端主体类型校验；即使带了令牌也不会被解析到 SecurityContext。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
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
| `path` | `ticket` | `java.lang.String` | 是 | - |  |
| `queryOrForm` | `anti` | `java.lang.String` | 是 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（9 处） |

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
      "additionalProperties": true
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：公开白名单接口 POST /qr/qrStatus/{ticket}（旧 console 轮询扫码状态）：SecurityConfig 白名单跳过认证与主体校验。流程为 anti 校验、读取 Redis 票据并按 userId=0 返回 554、抢 loginLock 后删除票据消费；再查 xhy_user 与 zp_chamber 校验用户、协会与产品有效期，按 actionId 分控制台与普通用户两条链路组装身份、token、chamberInfo 与 z-token 返回。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（请求进入服务后首先执行） | AntiUtil.checkAnti(anti, redisUtil) 校验 anti 解密、格式与 Redis 时间戳防回退 | AntiUtil.checkAnti | 非法 anti 抛 ValidateException（业务码 447） | `xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L344-L345`, `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200` |
| 2 | 无条件（anti 校验通过后执行） | redisUtil.hget(ticket, "userId")、hget(ticket, "actionId") 读取旧票；任一为 null 抛 BizException(456,"二维码已过期！")，否则解析 actionId 并用 getExpire(ticket) 取剩余 TTL | Redis ticket, RedisUtil.hget/getExpire | 票据缺失返回 456；否则得到 userId、actionId 与 TTL | `xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L346-L352`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L225-L231` |
| 3 | 仅在 L353 if (Long.parseLong(uId.toString()) == 0L) 成立时触发 | 抛 BizException(554, String.valueOf(ttl))，用剩余 TTL 表示等待扫码的秒数 | QrLoginService.statusLegacy | HTTP 200、业务码 554，消息为二维码剩余 TTL | `xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L352-L355` |
| 4 | 无条件（userId 非 0 后执行） | redisUtil.tryLock("loginLock:"+ticket, 60000) 抢登录锁，失败抛 456；成功后 hget 复查 userId，不一致则 del(lockKey) 并抛 456，一致则 del(ticket) 消费票据 | Redis loginLock, Redis ticket | 抢锁失败或并发改写返回 456；正常则票据被删除并继续 | `xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L357-L367`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L635-L643` |
| 5 | 无条件（票据消费成功后执行） | memberUserService.getByIdWithMemberInfo(userId) 查询 xhy_user 并填充成员、公司信息，用户为空抛 BizException(466,"用户不存在！") | xhy_user, xhy_member_user, xhy_member | 查无用户返回 466，正常得到 XhyUser | `xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L369-L372`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` |
| 6 | 无条件（用户查询成功后执行） | chamberService.findById(user.getShId()) 读 zp_chamber，为空抛 BizException(456)；setSecret(null) 去掉密钥，expireTime 早于当前抛 ValidateException | zp_chamber, ChamberServiceImpl.findById | 协会缺失返回 456；产品已停用返回 447 | `xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L374-L381`, `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L110-L113` |
| 7 | 仅在 L383 if (actionId == QrActionEnum.CONSOLE_LOGIN.getActionId()) 成立时触发 | adminService.getByUserId(userId) 读 xhy_admin，为空抛 BizException(567)；applyDefaultAdminIdentity 读取 xhy_admin_user_role、xhy_admin_role、zp_chamber_branch 组装身份列表，putBranchName 写 branchName | xhy_admin, xhy_admin_user_role, xhy_admin_role | 非管理员返回 567；成功则 res 写入管理端身份与 branchName | `xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L383-L389`, `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminUserRoleServiceImpl.java#L63` |
| 8 | 仅在 L269 if (normalizedBranchId > 0) 成立时触发 | 身份组装中 chamberBranchMapper.selectByPrimaryKey(id) 读取 zp_chamber_branch 明细，jobMapper.selectByExample 读取 zp_job 岗位信息 | zp_chamber_branch, zp_job | 按分支机构 ID 补全机构与岗位信息 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L269-L276`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848` |
| 9 | 仅在 L383 else !(actionId == QrActionEnum.CONSOLE_LOGIN.getActionId()) 成立时触发 | memberUserService.disposeJobNameForWxUserInfo(user) 补公司岗位名，tokenGenerator.getToken(user.getId(), PrincipalType.USER) 生成访问 token，res 写入 token 与 admin（用户） | TokenGenerator.getToken, res.token | 普通用户链路返回 token 与用户信息 | `xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L390-L394` |
| 10 | 仅在 L44 switch (principalType) 成立时触发 | XhyPrincipalService.getPrincipal 按 principalType 分支调用 userMapper.getById、loginMapper.getById4Principal、companyMapper.getById 读取 xhy_user、zp_login、xhy_member、xhy_company 等主体信息 | xhy_user, zp_login, xhy_member | 返回对应 Principal；principal 为 null 抛 AuthenticationCredentialsNotFoundException | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyPrincipalService.java#L49`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyPrincipalService.java#L52` |
| 11 | 无条件（分支处理完成后执行） | res.put("chamberInfo", chamber)、res.put("z-token", AESUtil.aesEncrypt(chamber.getId().toString()))，控制器以 ResponseUtil.ok(statusLegacy(ticket, anti)) 返回 | AESUtil.aesEncrypt, ResponseUtil.ok | HTTP 200、业务码 0，返回 token、admin 或管理端身份、chamberInfo 与 z-token | `xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L396-L398`, `xhy-api/src/main/java/com/shy/qr/controller/AdminQrController.java#L49-L52` |

### 5.2 副作用汇总

- **redis** `Redis ticket 与 loginLock:{ticket}`：hget 读取 ticket 的 userId/actionId、getExpire 取 TTL；tryLock("loginLock:"+ticket, 60000) 抢占登录锁；成功后 del(ticket) 消费票据，并发不一致时 del(lockKey)（`xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L346-L367`）
- **redis** `LAST_ANTI_TIME_KEY_PREFIX:{clientId}`：AntiUtil.checkAnti 读取上次 anti 时间戳，缺失时 redisUtil.set 写入（TEN_MINUTE_SECONDS）做防回退（`xhy-api/src/main/java/com/shy/qr/util/AntiUtil.java#L74-L84`）
- **other** `数据源路由 @DataSource(DataSourceType.WRITE)`：XhyPrincipalService.getPrincipal 标注 @DataSource(DataSourceType.WRITE)，主体查询走写库数据源（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyPrincipalService.java#L41`）

### 5.3 边界条件与异常分支

- 缺少必填参数 anti（ticket 为路径变量） → 返回 HTTP 200、业务码 443（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- anti 为空或过短、解密失败、格式非法或时间戳不大于上次记录 → 返回 HTTP 200、业务码 447（非法请求-1/2/…-5）（`xhy-api/src/main/java/com/shy/qr/util/AntiUtil.java#L40-L41`, `xhy-api/src/main/java/com/shy/qr/util/AntiUtil.java#L81-L82`）
- 票据 userId/actionId 缺失、抢锁失败或 userId 被并发改写 → 返回 HTTP 200、业务码 456（二维码已过期/请重新获取/已过期！！）（`xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L348-L349`, `xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L359-L365`）
- userId 仍为 0（用户尚未扫码） → 返回 HTTP 200、业务码 554，消息为二维码剩余 TTL（`xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L353-L354`）
- userId 对应用户不存在 → 返回 HTTP 200、业务码 466，“用户不存在！”（`xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L371-L372`）
- 用户所属协会不存在 → 返回 HTTP 200、业务码 456，“未找到协会信息！”（`xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L375-L376`）
- 协会 expireTime 早于当前时间（产品已停用） → 返回 HTTP 200、业务码 447，“无法登录，抱歉您的产品已停用！”（`xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L379-L380`）
- console 登录类型但账号不是管理员 → 返回 HTTP 200、业务码 567，“当前账号非管理员，无法登陆！”（`xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L385-L386`）

### 5.4 静态不可判定 / 待核实项

- 二维码有效期依赖 Redis ticket 的 TTL（QrV2Constants 常量未展示）与扫码方写入状态的时机，静态无法复算。
- tryLock 使用 60000ms 过期但成功路径未显式释放 loginLock，锁的自动过期行为依赖 Redis 实现细节。
- tokenGenerator.getToken 实现被截断，是否写 token 缓存及是否调用 getPrincipal 未完全展开。
- XhyPrincipalService.getPrincipal 的 switch(principalType) 分支与各 XML 查询未全部展开（切片截断）。
- memberUserService.getByIdWithMemberInfo 的底层查询与事务边界未完整展示。
- AESUtil.aesEncrypt 使用的密钥与配置未在切片中展示，z-token 生成细节无法静态核实。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_chamber` | 无条件 | `chamberMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L112` |
| `read` (SELECT) | `xhy_admin` | L383 if (actionId == QrActionEnum.CONSOLE_LOGIN.getActionId()) | `adminMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L70` |
| `read` (SELECT) | `xhy_user` | L44 switch (principalType) | `userMapper.getById(id)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyPrincipalService.java#L49` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyUserMapper.xml#L123-134` |
| `read` (SELECT) | `xhy_admin` | L44 switch (principalType) | `userMapper.getById(id)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyPrincipalService.java#L49` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyUserMapper.xml#L123-134` |
| `read` (SELECT) | `zp_login` | L44 switch (principalType) | `loginMapper.getById4Principal(id)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyPrincipalService.java#L52` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/ZpLoginMapper.xml#L29-37` |
| `read` (SELECT) | `xhy_user` | L44 switch (principalType) | `loginMapper.getById4Principal(id)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyPrincipalService.java#L52` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/ZpLoginMapper.xml#L29-37` |
| `read` (SELECT) | `xhy_admin` | L44 switch (principalType) | `loginMapper.getById4Principal(id)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyPrincipalService.java#L52` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/ZpLoginMapper.xml#L29-37` |
| `read` (SELECT) | `xhy_member` | L44 switch (principalType) | `loginMapper.getById4Principal(id)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyPrincipalService.java#L52` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/ZpLoginMapper.xml#L29-37` |
| `read` (SELECT) | `xhy_company` | L44 switch (principalType) | `companyMapper.getById(id)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyPrincipalService.java#L55` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L233-241` |
| `read` (SELECT) | `xhy_member` | L44 switch (principalType) | `companyMapper.getById(id)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyPrincipalService.java#L55` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L233-241` |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `xhy_admin_user_role` | L383 if (actionId == QrActionEnum.CONSOLE_LOGIN.getActionId()) | `adminUserRoleMapper.selectByExample(example)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminUserRoleServiceImpl.java#L63` |
| `read` (SELECT) | `xhy_admin` | L383 if (actionId == QrActionEnum.CONSOLE_LOGIN.getActionId()) | `adminMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L296` |
| `read` (SELECT) | `xhy_member_user` | 无条件 | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member_offer` | 无条件 | `memberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L37` |
| `read` (SELECT) | `xhy_admin_role` | L383 if (actionId == QrActionEnum.CONSOLE_LOGIN.getActionId()) | `adminRoleMapper.selectByExample(example)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminRoleQueryServiceImpl.java#L37` |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131` |
| `read` (SELECT) | `zp_chamber_branch` | 无条件 | `chamberBranchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332` |
| `read` (SELECT) | `zp_chamber_branch` | L269 if (normalizedBranchId > 0) | `chamberBranchMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L276` |
| `read` (SELECT) | `zp_job` | 无条件 | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `com.shy.common.exception.BizException` | `-` | L348 if (uId == null \|\| actionIdObj == null) | `new BizException(456,"二维码已过期！")` | `xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L349` |
| `com.shy.common.exception.BizException` | `-` | L353 if (Long.parseLong(uId.toString()) == 0L) | `new BizException(554,String.valueOf(ttl))` | `xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L354` |
| `com.shy.common.exception.BizException` | `-` | L359 if (!redisUtil.tryLock(lockKey,60000)) | `new BizException(456,"二维码已过期，请重新获取！")` | `xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L360` |
| `com.shy.common.exception.BizException` | `-` | L363 if (currentUserId == null \|\| Long.parseLong(currentUserId.toString()) != userId) | `new BizException(456,"二维码已过期！！")` | `xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L365` |
| `com.shy.common.exception.BizException` | `-` | L371 if (user == null) | `new BizException(466,"用户不存在！")` | `xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L372` |
| `com.shy.common.exception.BizException` | `-` | L375 if (chamber == null) | `new BizException(456,"未找到协会信息！")` | `xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L376` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L379 if (DateUtil.offsetDay(chamber.getExpireTime(),0).before(new Date())) | `new ValidateException("无法登录，抱歉您的产品已停用！")` | `xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L380` |
| `com.shy.common.exception.BizException` | `-` | L385 if (admin == null) | `new BizException(567,"当前账号非管理员，无法登陆！")` | `xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L386` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L40 if (CommonUtil.isBlank(anti) \|\| anti.length() < ANTI_MIN_LENGTH) | `new ValidateException("非法请求-1！")` | `xhy-api/src/main/java/com/shy/qr/util/AntiUtil.java#L41` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L47 if (antiPlain == null) | `new ValidateException("非法请求-2！")` | `xhy-api/src/main/java/com/shy/qr/util/AntiUtil.java#L48` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L54 if (CommonUtil.isBlank(clientId) \|\| clientId.length() != 32) | `new ValidateException("非法请求-3！")` | `xhy-api/src/main/java/com/shy/qr/util/AntiUtil.java#L55` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L59 if (!CommonUtil.isNumeric(timestampStr) \|\| timestampStr.length() != 13) | `new ValidateException("非法请求-4！")` | `xhy-api/src/main/java/com/shy/qr/util/AntiUtil.java#L60` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L65 if (qrRect.length != 4) | `new ValidateException("非法请求-6！")` | `xhy-api/src/main/java/com/shy/qr/util/AntiUtil.java#L66` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L70 if (mousePos.length != 2) | `new ValidateException("非法请求-7！")` | `xhy-api/src/main/java/com/shy/qr/util/AntiUtil.java#L71` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L81 if (Long.parseLong(timestampStr) <= Long.parseLong(lastTimeStr)) | `new ValidateException("非法请求-5！")` | `xhy-api/src/main/java/com/shy/qr/util/AntiUtil.java#L82` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L51 else !(antiInfos.length >= 5) | `new ValidateException("非法请求！-8")` | `xhy-api/src/main/java/com/shy/qr/util/AntiUtil.java#L88` |
| `com.shy.common.exception.BizException` | `-` | L255 if (principal == null) | `new BizException(466,"管理员信息异常！")` | `xhy-api/src/main/java/com/shy/login/service/AdminLoginService.java#L256` |
| `org.springframework.security.authentication.AuthenticationCredentialsNotFoundException` | `-` | L57 if (principal == null) | `new AuthenticationCredentialsNotFoundException("用户不存在,id:" + id)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyPrincipalService.java#L58` |

- **事务/异步/数据源/缓存**：`@DataSource` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyPrincipalService.java#L41`)
- **事件 / Redis / MQ 交互**：`hget` (`xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L346`); `hget` (`xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L347`); `getExpire` (`xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L352`); `tryLock` (`xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L359`); `hget` (`xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L362`); `del` (`xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L364`); `del` (`xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L367`); `get` (`xhy-api/src/main/java/com/shy/qr/util/AntiUtil.java#L75`); `set` (`xhy-api/src/main/java/com/shy/qr/util/AntiUtil.java#L78`); `opsForHash` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L227`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/50 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.qr.controller.AdminQrController#qrStatus(java.lang.String,java.lang.String)` → `xhy-api/src/main/java/com/shy/qr/controller/AdminQrController.java#L46-L52`
- `[L1 service]` `com.shy.qr.service.QrLoginService#statusLegacy(java.lang.String,java.lang.String)` → `xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L341-L399`
- `[L2 other]` `com.shy.qr.util.AntiUtil#checkAnti(java.lang.String,com.shy.common.util.RedisUtil)` → `xhy-api/src/main/java/com/shy/qr/util/AntiUtil.java#L26-L90`
- `[L2 other]` `com.shy.common.util.RedisUtil#hget(java.lang.String,java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L218-L231`
- `[L2 other]` `com.shy.common.util.RedisUtil#getExpire(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L53-L66`
- `[L2 other]` `com.shy.common.util.RedisUtil#tryLock(java.lang.String,long)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L628-L643`
- `[L2 other]` `com.shy.common.util.RedisUtil#del(java.lang.String[])` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L84-L104`（条件：`L363 if (currentUserId == null || Long.parseLong(currentUserId.toString()) != userId)`）
- `[L2 service]` `com.shy.db.service.impl.MemberUserServiceImpl#getByIdWithMemberInfo(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L132-L136`
- `[L2 service]` `com.shy.db.service.impl.ChamberServiceImpl#findById(java.lang.Integer)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L110-L113`
- `[L2 service]` `com.shy.db.service.impl.AdminServiceImpl#getByUserId(java.lang.Long)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L64-L76`（条件：`L383 if (actionId == QrActionEnum.CONSOLE_LOGIN.getActionId())`）
- `[L2 service]` `com.shy.login.service.AdminLoginService#applyDefaultAdminIdentity(java.util.Map,com.shy.db.entity.XhyAdmin,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/login/service/AdminLoginService.java#L206-L220`（条件：`L383 if (actionId == QrActionEnum.CONSOLE_LOGIN.getActionId())`）
- `[L2 service]` `com.shy.login.service.AdminLoginService#putBranchName(java.util.Map,com.shy.db.vo.AdminIdentityVo)` → `xhy-api/src/main/java/com/shy/login/service/AdminLoginService.java#L280-L286`（条件：`L383 if (actionId == QrActionEnum.CONSOLE_LOGIN.getActionId())`）
- `[L2 service]` `com.shy.db.service.impl.MemberUserServiceImpl#disposeJobNameForWxUserInfo(com.shy.db.entity.XhyUser)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1830-L1852`（条件：`L383 else !(actionId == QrActionEnum.CONSOLE_LOGIN.getActionId())`）
- `[L2 component]` `com.shy.db.util.TokenGenerator#getToken(java.lang.Long,com.shy.common.auth.entity.PrincipalType)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/util/TokenGenerator.java#L30-L36`（条件：`L383 else !(actionId == QrActionEnum.CONSOLE_LOGIN.getActionId())`）
- `[L2 other]` `com.shy.common.util.AESUtil#aesEncrypt(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/AESUtil.java#L89-L97`
- `[L3 component]` `com.shy.qr.util.DesUtils4Mnp#decrypt(java.lang.String)` → `xhy-api/src/main/java/com/shy/qr/util/DesUtils4Mnp.java#L85-L102`
- `[L3 other]` `com.shy.common.util.RedisUtil#get(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146`（条件：`L51 if (antiInfos.length >= 5)`）
- `[L3 other]` `com.shy.common.util.RedisUtil#set(java.lang.String,java.lang.Object,long)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L176-L198`（条件：`L76 if (lastTimeStr == null)`）
- `[L3 service]` `com.shy.db.service.impl.MemberUserQueryServiceImpl#getByIdWithMemberInfo(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L42-L50`
- `[L3 service]` `com.shy.db.service.impl.AdminServiceImpl#applyUserInfo(com.shy.db.entity.XhyAdmin,com.shy.db.entity.XhyUser)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L110-L118`（条件：`L383 if (actionId == QrActionEnum.CONSOLE_LOGIN.getActionId())`）
- `[L3 service]` `com.shy.db.service.impl.UserServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116`（条件：`L383 if (actionId == QrActionEnum.CONSOLE_LOGIN.getActionId())`）
- `[L3 service]` `com.shy.db.service.impl.AdminUserRoleServiceImpl#getAdminIdentities(java.lang.Integer,com.shy.db.entity.XhyAdmin)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminUserRoleServiceImpl.java#L239-L259`（条件：`L383 if (actionId == QrActionEnum.CONSOLE_LOGIN.getActionId())`）
- `[L3 service]` `com.shy.login.service.AdminLoginService#applyAdminIdentity(java.util.Map,com.shy.db.entity.XhyAdmin,java.util.List,com.shy.db.vo.AdminIdentityVo,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/login/service/AdminLoginService.java#L235-L278`（条件：`L383 if (actionId == QrActionEnum.CONSOLE_LOGIN.getActionId())`）
- `[L3 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L49-L58`（条件：`L383 else !(actionId == QrActionEnum.CONSOLE_LOGIN.getActionId())`）
