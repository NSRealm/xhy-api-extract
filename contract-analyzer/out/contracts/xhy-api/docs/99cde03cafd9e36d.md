# `POST /mina/wx/user/changeMobile` — 更换当前用户手机号

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `99cde03cafd9e36d` |
| 声明路径模板 | `/${minaCp.name}/wx/user/changeMobile` |
| 解析后路径 | `/mina/wx/user/changeMobile` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxUserController#changeMobile(java.lang.Integer,java.lang.String,java.lang.String,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxUserController.java#L304-L311` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：57） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 80 | `paramInjection` | `param.request-user` | 服务端从登录会话自动向标注 @RequestUser 的 Long 形参注入当前用户 userId（调用方无需也不能通过请求参数伪造）；value=true 时要求已登录且已绑定用户，value=false 时游客默认注入 0L。 |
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
| `queryOrForm` | `shId` | `java.lang.Integer` | 是 | - |  |
| `queryOrForm` | `mobile` | `java.lang.String` | 是 | - |  |
| `queryOrForm` | `verificationCode` | `java.lang.String` | 是 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `currentUserId` | `auth.user` | 是 | `java.lang.Long` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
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

*(当前为静态确定性行为骨架；可通过 `prepare_llm_slices.py` + `wf_narrate_behaviors.py` 补充自然语言条件行为说明)*

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `xhy_form_answer` | L3738 if (exist == null) | `answerMapper.insertSelective(formAnswer)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3742` |
| `write` (DML) | `xhy_form_answer` | L3738 else !(exist == null) | `answerMapper.updateByPrimaryKeySelective(exist)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3749` |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L108` |
| `write` (DML) | `xhy_user` | 无条件 | `userMapper.updateByPrimaryKeySelective(user)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L71` |
| `read` (SELECT) | `xhy_global_form_config` | 无条件 | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `zp_expert_info` | L798 if (mobileOwner != null) | `expertInfoMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L76` |
| `read` (SELECT) | `xhy_member` | L872 if (owner.getCompanyId() != null && owner.getCompanyId() != 0L) | `memberMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L154` |
| `read` (SELECT) | `xhy_user` | L798 if (mobileOwner != null) | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L100` |
| `write` (DML) | `xhy_user` | L798 if (mobileOwner != null) | `userMapper.logicDeleteById(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L101` |
| `write` (DML) | `zp_login` | L798 if (mobileOwner != null) | `loginMapper.deleteByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginWriteServiceImpl.java#L121` |
| `read` (SELECT) | `xhy_form_answer` | 无条件 | `answerMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L51` |
| `read` (SELECT) | `xhy_member_user` | L798 if (mobileOwner != null) | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member` | L798 if (mobileOwner != null) | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member_offer` | L798 if (mobileOwner != null) | `memberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L37` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `read` (SELECT) | `xhy_form_field` | L3738 else !(exist == null) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |
| `read` (SELECT) | `xhy_member` | L798 if (mobileOwner != null) | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131` |
| `read` (SELECT) | `zp_chamber_branch` | L798 if (mobileOwner != null) | `chamberBranchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332` |
| `read` (SELECT) | `zp_job` | L798 if (mobileOwner != null) | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(StringUtils.isBlank(verificationCode),"请输入验证码！")` | `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L791` |
| `com.shy.common.exception.BizException` | `-` | L800 if (blockingIdentity != null) | `new BizException(ERRNO_MOBILE_HAS_IDENTITY,StrUtil.format("该手机号账号存在{}身份，不能更换，请联系秘书处。",blockingIdentity))` | `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L801` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formConfig == null \|\| formConfig.getUserPool() == null,"未找到用户表单配置！")` | `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L814` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(currentUserId == null,"用户未登录！")` | `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L835` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(StringUtils.isBlank(mobile),"请输入手机号！")` | `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L836` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(user == null \|\| Boolean.TRUE.equals(user.getDeleted()),"用户不存在或已注销！")` | `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L842` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!Objects.equals(user.getShId(),shId),"商会信息不匹配！")` | `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L843` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(Objects.equals(user.getMobile(),mobile),"新手机号与当前手机号一致！")` | `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L844` |
| `com.shy.common.exception.BizException` | `-` | L37 if (redisUtil.get(lockKey) != null) | `new BizException(scene.getLockedCode(),scene.getLockedMsg())` | `xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L38` |
| `com.shy.common.exception.BizException` | `-` | L43 if (cached == null && !scene.isExpiredAsWrong()) | `new BizException(scene.getExpiredCode(),scene.getExpiredMsg())` | `xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L44` |
| `com.shy.common.exception.BizException` | `-` | L49 if (errorTimes != null && Integer.parseInt(errorTimes.toString()) >= scene.getMaxErrorsBeforeLock()) | `new BizException(scene.getCountLockCode(),scene.getCountLockMsg())` | `xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L54` |
| `com.shy.common.exception.BizException` | `-` | L57 if (cached == null \|\| !String.valueOf(cached).equals(code)) | `new BizException(scene.getWrongCode(),scene.getWrongMsg())` | `xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L60` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L789`), `@Transactional` (`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L94`), `@DataSource` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginWriteServiceImpl.java#L108`)
- **事件 / Redis / MQ 交互**：`get` (`xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L37`); `get` (`xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L42`); `get` (`xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L48`); `set` (`xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L50`); `del` (`xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L52`); `incr` (`xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L58`); `expire` (`xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L59`); `del` (`xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L65`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/57 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxUserController#changeMobile(java.lang.Integer,java.lang.String,java.lang.String,java.lang.Long)` → `xhy-api/src/main/java/com/shy/wx/controller/WxUserController.java#L304-L311`
- `[L1 service]` `com.shy.wx.service.WxMyInfoService#updateMobile(java.lang.Integer,java.lang.Long,java.lang.String,java.lang.String)` → `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L781-L825`
- `[L2 service]` `com.shy.wx.service.WxMyInfoService#checkChangeMobile(java.lang.Integer,java.lang.Long,java.lang.String)` → `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L827-L846`
- `[L2 service]` `com.shy.login.service.LoginGuardService#verifySms(com.shy.login.service.SmsCodeScene,java.lang.String,java.lang.String)` → `xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L31-L62`
- `[L2 service]` `com.shy.db.service.impl.UserServiceImpl#getExistMobile(java.lang.Integer,java.lang.String,java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L83-L86`
- `[L2 service]` `com.shy.wx.service.WxMyInfoService#resolveBlockingIdentity(com.shy.db.entity.XhyUser)` → `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L848-L879`（条件：`L798 if (mobileOwner != null)`）
- `[L2 service]` `com.shy.wx.service.WxMyInfoService#softDeleteOccupiedUser(java.lang.Long)` → `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L881-L887`（条件：`L798 if (mobileOwner != null)`）
- `[L2 service]` `com.shy.db.service.impl.UserServiceImpl#updateById(com.shy.db.entity.XhyUser)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L78-L81`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#saveUserFieldAnswer(com.shy.db.entity.XhyFormAnswer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3735-L3751`
- `[L2 service]` `com.shy.login.service.LoginGuardService#clearSms(com.shy.login.service.SmsCodeScene,java.lang.String)` → `xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L64-L68`
- `[L3 service]` `com.shy.db.service.impl.UserServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116`
- `[L3 other]` `com.shy.common.util.RedisUtil#get(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146`
- `[L3 other]` `com.shy.common.util.RedisUtil#set(java.lang.String,java.lang.Object,long)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L176-L198`（条件：`L49 if (errorTimes != null && Integer.parseInt(errorTimes.toString()) >= scene.getMaxErrorsBeforeLock())`）
- `[L3 other]` `com.shy.common.util.RedisUtil#del(java.lang.String[])` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L84-L104`（条件：`L51 if (scene.isDeleteErrorOnLock())`）
- `[L3 other]` `com.shy.common.util.RedisUtil#incr(java.lang.String,long)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L200-L213`（条件：`L57 if (cached == null || !String.valueOf(cached).equals(code))`）
- `[L3 other]` `com.shy.common.util.RedisUtil#expire(java.lang.String,long)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L33-L51`（条件：`L57 if (cached == null || !String.valueOf(cached).equals(code))`）
- `[L3 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getExistMobile(java.lang.Integer,java.lang.String,java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L97-L109`
- `[L3 service]` `com.shy.db.service.impl.MemberUserServiceImpl#setMemberInfos(com.shy.db.entity.XhyUser)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L627-L631`（条件：`L798 if (mobileOwner != null)`）
- `[L3 other]` `com.shy.db.bo.JobNameFormatUtil#reviseJobName(java.lang.String,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/bo/JobNameFormatUtil.java#L21-L50`（条件：`L856 if (CollUtil.isNotEmpty(owner.getMemberInfos()))`）
- `[L3 service]` `com.shy.db.service.impl.ExpertServiceImpl#getByUserId(java.lang.Long)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertServiceImpl.java#L211-L214`（条件：`L798 if (mobileOwner != null)`）
- `[L3 service]` `com.shy.db.service.impl.MemberServiceImpl#getByCompanyId(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L172-L175`（条件：`L872 if (owner.getCompanyId() != null && owner.getCompanyId() != 0L)`）
- `[L3 service]` `com.shy.db.service.impl.UserServiceImpl#logicDeleteById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L98-L101`（条件：`L798 if (mobileOwner != null)`）
- `[L3 service]` `com.shy.db.service.impl.LoginServiceImpl#logout(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginServiceImpl.java#L311-L315`（条件：`L798 if (mobileOwner != null)`）
