# `POST /qr/loginByCode` — mms验证码登录

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `2ffbe76ec5f5cab5` |
| 声明路径模板 | `/qr/loginByCode` |
| 解析后路径 | `/qr/loginByCode` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.shy.qr.controller.MmsQrController#loginByCode(java.lang.Integer,java.lang.String,java.lang.String,java.lang.String,java.lang.String,javax.servlet.http.HttpServletRequest)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/qr/controller/MmsQrController.java#L109-L131` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：48） |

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
| `queryOrForm` | `shId` | `java.lang.Integer` | 是 | - |  |
| `queryOrForm` | `verifyCode` | `java.lang.String` | 是 | - |  |
| `queryOrForm` | `mobile` | `java.lang.String` | 是 | - |  |
| `queryOrForm` | `tcTicket` | `java.lang.String` | 否 | - |  |
| `queryOrForm` | `tcRandStr` | `java.lang.String` | 否 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：POST /qr/loginByCode 是 MMS 端短信验证码登录接口，位于 SecurityConfig 安全链白名单（public_ignore_path），完全跳过认证与主体校验。先由 LoginGuardService.verifySms 校验 Redis 短信验证码并用 clearSms 清理，再按 shId+mobile 查询 xhy_user；用户不存在时在事务内新增 xhy_user、初始化密码并批量写 xhy_form_answer，最后读取 zp_chamber 生成 USER token，返回用户、协会与 z-token。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（进入接口后立即执行） | loginGuardService.verifySms(SmsCodeScene.MMS_LOGIN, mobile, verifyCode) 读取 Redis 的 lockKey、codeKey、errorKey 并校验验证码，不通过抛 BizException | Redis MMS_LOGIN 场景 lock/code/error 键 | 校验通过继续；锁定、过期、错误次数超限或验证码错误时抛 BizException，HTTP 200、业务码由场景配置 | `xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L35-L62` |
| 2 | 仅在验证码校验通过后触发 | loginGuardService.clearSms(SmsCodeScene.MMS_LOGIN, mobile) 调 redisUtil.del 删除 lockKey、codeKey、errorKey 三个 Redis 键 | Redis MMS_LOGIN lock/code/error 键 | 短信验证码及错误计数从 Redis 移除，后续不再命中 | `xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L64-L68` |
| 3 | 无条件（前置校验通过后执行） | MemberUserService.getOneByMobile(shId, mobile) 执行 userMapper.selectByExampleLimitOne(example) 按 shId+mobile+deleted=0 查 xhy_user，命中后回填会员信息 | xhy_user, xhy_member, xhy_member_offer | 返回用户或 null；命中时 memberInfos、offers 已回填 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L162-L169`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L111-L119` |
| 4 | 仅在 L120 if (user == null) 时触发 | userService.createUserByAuthMobile(shId, mobile) 用 SequenceUtils.getLongSequence() 生成主键后执行 userMapper.insertSelective(user) 新增 xhy_user | xhy_user | 新用户落库并返回，供后续登录响应使用 | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L242-L257` |
| 5 | 仅在 L120 if (user == null) 时触发 | userPoolFormSupport.initUserPassword(shId, user.getId()) 按协会初始密码配置执行 userMapper.updateByPrimaryKeySelective(user) 更新 xhy_user | xhy_user | 未配置初始密码则不更新，配置则更新用户密码字段 | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/UserPoolFormSupport.java#L332-L349` |
| 6 | 仅在 L120 if (user == null) 时触发 | userPoolFormSupport.createUserPoolAnswerForMobile(shId, userId, phoneNumber) 执行 answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) 批量写 xhy_form_answer | xhy_form_answer | 按手机号初始化用户表单答案后返回，新建流程结束 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456` |
| 7 | 仅在 L120 if (user == null) 时触发 | memberUserService.setMemberInfos(user) 经 MemberUserQueryServiceImpl 读取会员与 offer 关联，回填 memberInfos、offers、memberId、userType、jobName | xhy_member, xhy_member_offer, xhy_member_user | 新用户的会员上下文补齐，供 token 与登录响应使用 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L627-L631`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L61-L91` |
| 8 | 无条件（前置校验通过后执行） | chamberService.findById(shId) 执行 chamberMapper.selectByPrimaryKey(shId) 读取 zp_chamber | zp_chamber | 得到协会对象，作为响应 chamber 与 z-token 加密来源 | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L110-L113` |
| 9 | 无条件（前置校验通过后执行） | memberLoginResponseService.putUserLogin(res, user, chamber) 先 disposeJobNameForWxUserInfo 补职务，再 tokenGenerator.getToken(userId, USER) 取 token，写入 token/chamber/users/z-token | AccessToken(USER), zp_chamber, xhy_user | res 含 USER token、协会、用户信息与 AES 加密 z-token | `xhy-api/src/main/java/com/shy/login/service/MemberLoginResponseService.java#L28-L38` |
| 10 | 无条件（前置校验通过后执行） | ResponseUtil.ok(res) 返回统一成功响应 | HTTP 响应体 | HTTP 200、业务码 0，data 为登录结果 | `xhy-api/src/main/java/com/shy/qr/controller/MmsQrController.java#L126-L130`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **db_write** `xhy_user`：createUserByAuthMobile 内 userMapper.insertSelective(user) 新增用户；initUserPassword 内 userMapper.updateByPrimaryKeySelective(user) 更新初始密码；两处均受 user == null 分支控制（`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L252`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/UserPoolFormSupport.java#L348`）
- **db_write** `xhy_form_answer`：createUserPoolAnswerForMobile 内 answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) 批量插入用户初始表单答案，受 user == null 分支控制（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456`）
- **redis** `MMS_LOGIN 短信验证码 lock/code/error 键`：verifySms 读取三类键；错误次数超限时 set(lockKey,1,lockSeconds) 并按需 del(errorKey)；验证码错误时 incr/expire errorKey；clearSms 删除三类键（`xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L35-L68`）
- **transaction** `@DataSource(DataSourceType.WRITE) + @Transactional(rollbackFor=Exception.class)`：控制器 loginByCode 声明 WRITE 数据源；createUserByAuthMobile 在事务内完成 xhy_user 新增与 xhy_form_answer 初始化，异常回滚（`xhy-api/src/main/java/com/shy/qr/controller/MmsQrController.java#L111`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L243`）

### 5.3 边界条件与异常分支

- lockKey 已存在（该手机号短信验证码登录被锁定） → HTTP 200、业务码为 SmsCodeScene.MMS_LOGIN 配置的 lockedCode，返回锁定提示（`xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L36-L39`）
- codeKey 不存在且场景未配置 expiredAsWrong → HTTP 200、业务码为场景配置的 expiredCode（验证码已过期）（`xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L41-L45`）
- errorKey 计数达到 maxErrorsBeforeLock → HTTP 200、业务码为场景配置的 countLockCode；同时 set lockKey，deleteErrorOnLock 时删除 errorKey（`xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L47-L54`）
- 缓存验证码不存在或与传入 verifyCode 不一致 → HTTP 200、业务码为场景配置的 wrongCode；errorKey 计数 +1 并设置过期时间（`xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L57-L60`）
- 缺少必填请求参数 shId、verifyCode 或 mobile → HTTP 200、业务码 443（缺少必填请求参数）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- 参数类型转换或绑定失败（如 shId 非整数） → HTTP 200、业务码 445（参数类型/校验失败）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- 新建用户时主键生成检测到系统时钟回拨 → 抛 RuntimeException("Clock moved backwards. Refusing to generate id")，由全局异常处理返回错误响应（`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L102-L103`）
- token 生成时按 id 查不到 principal → 抛 AuthenticationCredentialsNotFoundException("用户不存在,id:")，登录失败（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyPrincipalService.java#L57-L58`）

### 5.4 静态不可判定 / 待核实项

- SmsCodeScene.MMS_LOGIN 的 lockedCode、expiredCode、countLockCode、wrongCode 及文案来自场景配置，静态不可见。
- 短信验证码 key 前缀、最大错误次数、锁定与过期秒数由 SmsCodeScene 配置决定，未展开。
- genAccessToken 生成 token 的内部实现被截断，是否落库或写 Redis 未知。
- SequenceUtils.getLongSequence 完整实现与时钟回拨处理被截断。
- AESUtil.aesEncrypt 的密钥来源与加密细节未展开。
- initUserPassword 内部查询协会初始密码配置的来源未展示。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_chamber` | 无条件 | `chamberMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L112` |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L118` |
| `write` (DML) | `xhy_user` | L120 if (user == null) | `userMapper.insertSelective(user)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L252` |
| `write` (DML) | `xhy_user` | L120 if (user == null) | `userMapper.updateByPrimaryKeySelective(user)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/UserPoolFormSupport.java#L348` |
| `read` (SELECT) | `xhy_member_user` | L120 if (user == null) | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member` | L120 if (user == null) | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member_offer` | L120 if (user == null) | `memberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L37` |
| `read` (SELECT) | `xhy_user` | L44 switch (principalType) | `userMapper.getById(id)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyPrincipalService.java#L49` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyUserMapper.xml#L123-134` |
| `read` (SELECT) | `xhy_admin` | L44 switch (principalType) | `userMapper.getById(id)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyPrincipalService.java#L49` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyUserMapper.xml#L123-134` |
| `read` (SELECT) | `zp_login` | L44 switch (principalType) | `loginMapper.getById4Principal(id)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyPrincipalService.java#L52` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/ZpLoginMapper.xml#L29-37` |
| `read` (SELECT) | `xhy_user` | L44 switch (principalType) | `loginMapper.getById4Principal(id)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyPrincipalService.java#L52` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/ZpLoginMapper.xml#L29-37` |
| `read` (SELECT) | `xhy_admin` | L44 switch (principalType) | `loginMapper.getById4Principal(id)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyPrincipalService.java#L52` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/ZpLoginMapper.xml#L29-37` |
| `read` (SELECT) | `xhy_member` | L44 switch (principalType) | `loginMapper.getById4Principal(id)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyPrincipalService.java#L52` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/ZpLoginMapper.xml#L29-37` |
| `read` (SELECT) | `xhy_company` | L44 switch (principalType) | `companyMapper.getById(id)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyPrincipalService.java#L55` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L233-241` |
| `read` (SELECT) | `xhy_member` | L44 switch (principalType) | `companyMapper.getById(id)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyPrincipalService.java#L55` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L233-241` |
| `write` (DML) | `xhy_form_answer` | L120 if (user == null) | `answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456` |
| `read` (SELECT) | `xhy_member` | L120 if (user == null) | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131` |
| `read` (SELECT) | `zp_chamber_branch` | L120 if (user == null) | `chamberBranchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332` |
| `read` (SELECT) | `xhy_admin` | L44 switch (principalType) | `adminMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L296` |
| `read` (SELECT) | `xhy_global_config` | L120 if (user == null) | `globalConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L58` |
| `read` (SELECT) | `xhy_global_form_config` | L120 if (user == null) | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `zp_job` | L120 if (user == null) | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848` |
| `read` (SELECT) | `xhy_user` | L44 switch (principalType) | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `com.shy.common.exception.BizException` | `-` | L37 if (redisUtil.get(lockKey) != null) | `new BizException(scene.getLockedCode(),scene.getLockedMsg())` | `xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L38` |
| `com.shy.common.exception.BizException` | `-` | L43 if (cached == null && !scene.isExpiredAsWrong()) | `new BizException(scene.getExpiredCode(),scene.getExpiredMsg())` | `xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L44` |
| `com.shy.common.exception.BizException` | `-` | L49 if (errorTimes != null && Integer.parseInt(errorTimes.toString()) >= scene.getMaxErrorsBeforeLock()) | `new BizException(scene.getCountLockCode(),scene.getCountLockMsg())` | `xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L54` |
| `com.shy.common.exception.BizException` | `-` | L57 if (cached == null \|\| !String.valueOf(cached).equals(code)) | `new BizException(scene.getWrongCode(),scene.getWrongMsg())` | `xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L60` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `org.springframework.security.authentication.AuthenticationCredentialsNotFoundException` | `-` | L57 if (principal == null) | `new AuthenticationCredentialsNotFoundException("用户不存在,id:" + id)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyPrincipalService.java#L58` |

- **事务/异步/数据源/缓存**：`@DataSource` (`xhy-api/src/main/java/com/shy/qr/controller/MmsQrController.java#L111`), `@Transactional` (`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L243`), `@DataSource` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyPrincipalService.java#L41`)
- **事件 / Redis / MQ 交互**：`get` (`xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L37`); `get` (`xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L42`); `get` (`xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L48`); `set` (`xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L50`); `del` (`xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L52`); `incr` (`xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L58`); `expire` (`xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L59`); `del` (`xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L65`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/48 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.qr.controller.MmsQrController#loginByCode(java.lang.Integer,java.lang.String,java.lang.String,java.lang.String,java.lang.String,javax.servlet.http.HttpServletRequest)` → `xhy-api/src/main/java/com/shy/qr/controller/MmsQrController.java#L109-L131`
- `[L1 service]` `com.shy.login.service.LoginGuardService#verifySms(com.shy.login.service.SmsCodeScene,java.lang.String,java.lang.String)` → `xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L31-L62`
- `[L1 service]` `com.shy.login.service.LoginGuardService#clearSms(com.shy.login.service.SmsCodeScene,java.lang.String)` → `xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L64-L68`
- `[L1 service]` `com.shy.db.service.impl.MemberUserServiceImpl#getOneByMobile(java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L162-L169`
- `[L1 service]` `com.shy.db.service.impl.UserServiceImpl#createUserByAuthMobile(java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L573-L576`（条件：`L120 if (user == null)`）
- `[L1 service]` `com.shy.db.service.impl.MemberUserServiceImpl#setMemberInfos(com.shy.db.entity.XhyUser)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L627-L631`（条件：`L120 if (user == null)`）
- `[L1 service]` `com.shy.db.service.impl.ChamberServiceImpl#findById(java.lang.Integer)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L110-L113`
- `[L1 service]` `com.shy.login.service.MemberLoginResponseService#putUserLogin(java.util.Map,com.shy.db.entity.XhyUser,com.shy.db.entity.TkChamber)` → `xhy-api/src/main/java/com/shy/login/service/MemberLoginResponseService.java#L28-L38`
- `[L2 other]` `com.shy.common.util.RedisUtil#get(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146`
- `[L2 other]` `com.shy.common.util.RedisUtil#set(java.lang.String,java.lang.Object,long)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L176-L198`（条件：`L49 if (errorTimes != null && Integer.parseInt(errorTimes.toString()) >= scene.getMaxErrorsBeforeLock())`）
- `[L2 other]` `com.shy.common.util.RedisUtil#del(java.lang.String[])` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L84-L104`（条件：`L51 if (scene.isDeleteErrorOnLock())`）
- `[L2 other]` `com.shy.common.util.RedisUtil#incr(java.lang.String,long)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L200-L213`（条件：`L57 if (cached == null || !String.valueOf(cached).equals(code))`）
- `[L2 other]` `com.shy.common.util.RedisUtil#expire(java.lang.String,long)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L33-L51`（条件：`L57 if (cached == null || !String.valueOf(cached).equals(code))`）
- `[L2 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getOneByMobileWithoutMemberInfo(java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L111-L119`
- `[L2 service]` `com.shy.db.service.impl.UserWriteServiceImpl#createUserByAuthMobile(java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L242-L257`（条件：`L120 if (user == null)`）
- `[L2 service]` `com.shy.db.service.impl.MemberUserQueryServiceImpl#setMemberInfos(com.shy.db.entity.XhyUser)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L61-L91`（条件：`L120 if (user == null)`）
- `[L2 service]` `com.shy.db.service.impl.MemberUserServiceImpl#disposeJobNameForWxUserInfo(com.shy.db.entity.XhyUser)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1830-L1852`
- `[L2 component]` `com.shy.db.util.TokenGenerator#getToken(java.lang.Long,com.shy.common.auth.entity.PrincipalType)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/util/TokenGenerator.java#L30-L36`
- `[L2 other]` `com.shy.common.util.AESUtil#aesEncrypt(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/AESUtil.java#L89-L97`
- `[L3 other]` `com.shy.common.util.RedisUtil#set(java.lang.String,java.lang.Object)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L156-L174`（条件：`L186 else !(time > 0)`）
- `[L3 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`（条件：`L120 if (user == null)`）
- `[L3 component]` `com.shy.db.service.support.UserPoolFormSupport#initUserPassword(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/UserPoolFormSupport.java#L332-L349`（条件：`L120 if (user == null)`）
- `[L3 component]` `com.shy.db.service.support.UserPoolFormSupport#createUserPoolAnswerForMobile(java.lang.Integer,java.lang.Long,java.lang.String)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/UserPoolFormSupport.java#L68-L80`（条件：`L120 if (user == null)`）
- `[L3 service]` `com.shy.db.service.impl.MemberUserQueryServiceImpl#getMemberInfoByUserId(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L125-L132`（条件：`L120 if (user == null)`）
