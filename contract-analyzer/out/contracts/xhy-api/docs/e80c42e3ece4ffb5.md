# `POST /mina/wx/mail/submitUserInfo` — 邮箱绑定用户信息

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `e80c42e3ece4ffb5` |
| 声明路径模板 | `/${minaCp.name}/wx/mail/submitUserInfo` |
| 解析后路径 | `/mina/wx/mail/submitUserInfo` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxSmsController#submitUserInfo(com.shy.db.dto.LoginByEmailDto)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxSmsController.java#L142-L153` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：57） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

> Javadoc: 邮箱绑定用户信息 @param loginByEmailDto  邮箱验证登录实体 @return 登录结果

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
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
| `body` | `loginByEmailDto` | `com.shy.db.dto.LoginByEmailDto` | 是 | - |  |

#### 请求对象展开：`loginByEmailDto` (`com.shy.db.dto.LoginByEmailDto`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `shId` | `java.lang.Integer` | 是 | NotNull | 商会id |
| `wxOpenId` | `java.lang.String` | 是 | NotBlank | 微信openId |
| `username` | `java.lang.String` | 否 | - | 姓名 |
| `companyName` | `java.lang.String` | 否 | - | 单位名称 |
| `companyJob` | `java.lang.String` | 否 | - | 单位职务 |
| `email` | `java.lang.String` | 是 | NotBlank | 邮箱 |
| `mobile` | `java.lang.String` | 否 | - | 手机号码 |
| `mobileAreaCode` | `java.lang.String` | 否 | - | 手机区号 |
| `code` | `java.lang.String` | 是 | NotBlank | 邮箱验证码 |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（8 处） |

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

*(当前为静态确定性行为骨架；可通过 `prepare_llm_slices.py` + `wf_narrate_behaviors.py` 补充自然语言条件行为说明)*

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L118` |
| `write` (DML) | `xhy_user` | 无条件 | `userMapper.insertSelective(user)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L252` |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.selectByExample(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L143` |
| `write` (DML) | `xhy_user` | 无条件 | `userMapper.updateByPrimaryKeySelective(user)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/UserPoolFormSupport.java#L348` |
| `write` (DML) | `xhy_user` | 无条件 | `userMapper.updateByPrimaryKeySelective(user)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L577` |
| `write` (DML) | `zp_login` | L43 if (login == null) | `loginMapper.insertSelective(login)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginWriteServiceImpl.java#L53` |
| `write` (DML) | `zp_login` | L43 else !(login == null) | `loginMapper.updateByPrimaryKeySelective(login)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginWriteServiceImpl.java#L58` |
| `write` (DML) | `xhy_form_answer` | 无条件 | `answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456` |
| `read` (SELECT) | `zp_login` | 无条件 | `loginMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginQueryServiceImpl.java#L28` |
| `read` (SELECT) | `xhy_member` | L91 if (memberId != null && memberId > 0) | `memberMapper.selectByPrimaryKey(memberId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRowWriteSupport.java#L92` |
| `read` (SELECT) | `xhy_member_user` | 无条件 | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member_offer` | 无条件 | `memberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L37` |
| `read` (SELECT) | `xhy_global_config` | 无条件 | `globalConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L58` |
| `read` (SELECT) | `xhy_global_form_config` | 无条件 | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_company` | 无条件 | `companyPoolMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L801` |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131` |
| `read` (SELECT) | `zp_chamber_branch` | 无条件 | `chamberBranchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332` |
| `read` (SELECT) | `zp_job` | 无条件 | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L2021 if (user != null) | `new ValidateException("邮箱已经被占用！请重新验证！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L2022` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L2028 if (StringUtils.isBlank(mobile)) | `new ValidateException("手机号不能为空！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L2029` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L2031 if (StringUtils.isBlank(username)) | `new ValidateException("姓名不能为空！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L2032` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L2034 if (StringUtils.isBlank(companyName)) | `new ValidateException("单位名称不能为空！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L2035` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L2040 if (exist != null) | `new ValidateException("手机号码已被占用！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L2041` |
| `java.lang.RuntimeException` | `-` | L33 if (redisUtil.get(lockKey) != null) | `lockError(responseStyle)` | `xhy-common/src/main/java/com/shy/common/login/EmailCodeGuard.java#L34` |
| `java.lang.RuntimeException` | `-` | L39 if (errorTimes != null && Integer.parseInt(errorTimes.toString()) >= MAX_ERRORS) | `lockError(responseStyle)` | `xhy-common/src/main/java/com/shy/common/login/EmailCodeGuard.java#L41` |
| `com.shy.common.exception.BizException` | `-` | L45 if (cached == null && responseStyle) | `new BizException(452,"验证码已过期！")` | `xhy-common/src/main/java/com/shy/common/login/EmailCodeGuard.java#L46` |
| `com.shy.common.exception.BizException` | `-` | L51 if (responseStyle) | `new BizException(433,"验证码错误！")` | `xhy-common/src/main/java/com/shy/common/login/EmailCodeGuard.java#L52` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L48 if (cached == null \|\| !String.valueOf(cached).equals(code)) | `new ValidateException("验证码错误！")` | `xhy-common/src/main/java/com/shy/common/login/EmailCodeGuard.java#L54` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L186 if (userList.size() > 1) | `new ValidateException("当前邮箱绑定了多个用户！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L187` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(request == null,"未获取到请求信息！")` | `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L90` |
| `com.shy.common.exception.AuthorityExpiredException` | `-` | L95 if (authentication == null) | `new AuthorityExpiredException()` | `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L96` |
| `com.shy.common.exception.AuthorityExpiredException` | `-` | L134 if (mustExist && StringUtils.isBlank(token)) | `new AuthorityExpiredException()` | `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L135` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L2014`), `@Transactional` (`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L243`), `@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginWriteServiceImpl.java#L39`)
- **事件 / Redis / MQ 交互**：`get` (`xhy-common/src/main/java/com/shy/common/login/EmailCodeGuard.java#L33`); `get` (`xhy-common/src/main/java/com/shy/common/login/EmailCodeGuard.java#L38`); `set` (`xhy-common/src/main/java/com/shy/common/login/EmailCodeGuard.java#L40`); `get` (`xhy-common/src/main/java/com/shy/common/login/EmailCodeGuard.java#L44`); `incr` (`xhy-common/src/main/java/com/shy/common/login/EmailCodeGuard.java#L49`); `expire` (`xhy-common/src/main/java/com/shy/common/login/EmailCodeGuard.java#L50`); `del` (`xhy-common/src/main/java/com/shy/common/login/EmailCodeGuard.java#L59`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/57 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxSmsController#submitUserInfo(com.shy.db.dto.LoginByEmailDto)` → `xhy-api/src/main/java/com/shy/wx/controller/WxSmsController.java#L142-L153`
- `[L1 service]` `com.shy.db.service.impl.MemberUserServiceImpl#submitUserInfo(com.shy.db.dto.LoginByEmailDto)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L2013-L2058`
- `[L2 service]` `com.shy.common.login.EmailCodeGuard#verify(java.lang.String,java.lang.String,boolean)` → `xhy-common/src/main/java/com/shy/common/login/EmailCodeGuard.java#L26-L56`
- `[L2 service]` `com.shy.db.service.impl.MemberUserServiceImpl#getOneByEmail(java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L180-L192`
- `[L2 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getOneByMobileWithoutMemberInfo(java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L111-L119`
- `[L2 service]` `com.shy.db.service.impl.UserWriteServiceImpl#createUserByAuthMobile(java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L242-L257`
- `[L2 service]` `com.shy.db.service.impl.UserWriteServiceImpl#bindingCompany(com.shy.db.entity.XhyUser,boolean)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L272-L275`
- `[L2 service]` `com.shy.db.service.impl.MemberUserServiceImpl#disposeJobNameForWxUserInfo(com.shy.db.entity.XhyUser)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1830-L1852`
- `[L2 service]` `com.shy.db.service.impl.MemberUserServiceImpl#userClaim(java.lang.Integer,java.lang.String,com.shy.db.entity.XhyUser)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L2060-L2072`
- `[L2 service]` `com.shy.common.login.EmailCodeGuard#clear(java.lang.String,boolean)` → `xhy-common/src/main/java/com/shy/common/login/EmailCodeGuard.java#L58-L62`
- `[L3 service]` `com.shy.common.login.EmailCodeGuard#lockKey(java.lang.String,boolean)` → `xhy-common/src/main/java/com/shy/common/login/EmailCodeGuard.java#L68-L70`
- `[L3 other]` `com.shy.common.util.RedisUtil#get(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146`
- `[L3 service]` `com.shy.common.login.EmailCodeGuard#lockError(boolean)` → `xhy-common/src/main/java/com/shy/common/login/EmailCodeGuard.java#L72-L77`（条件：`L33 if (redisUtil.get(lockKey) != null)`）
- `[L3 service]` `com.shy.common.login.EmailCodeGuard#errorKey(java.lang.String,boolean)` → `xhy-common/src/main/java/com/shy/common/login/EmailCodeGuard.java#L64-L66`
- `[L3 other]` `com.shy.common.util.RedisUtil#set(java.lang.String,java.lang.Object,long)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L176-L198`（条件：`L39 if (errorTimes != null && Integer.parseInt(errorTimes.toString()) >= MAX_ERRORS)`）
- `[L3 other]` `com.shy.common.util.RedisUtil#incr(java.lang.String,long)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L200-L213`（条件：`L48 if (cached == null || !String.valueOf(cached).equals(code))`）
- `[L3 other]` `com.shy.common.util.RedisUtil#expire(java.lang.String,long)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L33-L51`（条件：`L48 if (cached == null || !String.valueOf(cached).equals(code))`）
- `[L3 service]` `com.shy.db.service.impl.UserQueryServiceImpl#findByEmail(java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L139-L144`
- `[L3 service]` `com.shy.db.service.impl.MemberUserServiceImpl#setMemberInfos(com.shy.db.entity.XhyUser)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L627-L631`
- `[L3 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`
- `[L3 component]` `com.shy.db.service.support.UserPoolFormSupport#initUserPassword(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/UserPoolFormSupport.java#L332-L349`
- `[L3 component]` `com.shy.db.service.support.UserPoolFormSupport#createUserPoolAnswerForMobile(java.lang.Integer,java.lang.Long,java.lang.String)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/UserPoolFormSupport.java#L68-L80`
- `[L3 service]` `com.shy.db.service.impl.UserWriteServiceImpl#bindUserCompany(com.shy.db.entity.XhyUser,java.lang.Boolean)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L575-L578`
- `[L3 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L49-L58`
