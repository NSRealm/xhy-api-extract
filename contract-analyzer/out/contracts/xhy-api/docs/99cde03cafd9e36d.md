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
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：小程序会员端更换当前用户手机号接口（POST /mina/wx/user/changeMobile，@Idempotent 幂等）。基于 Redis Bearer 令牌与 @RequestUser 注入身份，先校验验证码非空、登录用户与 shId/手机号基础条件，再经 Redis 短信验证码场景校验。验码后查占号账号：有会员/任职/员工/专家身份抛 BizException 拒绝，纯用户则软删腾号；随后在 @Transactional 内更新 xhy_user 手机号、写 xhy_form_answer 用户资料池答案并删除 zp_login 登录行，最后清理验证码缓存。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 入口 @Idempotent；校验 verificationCode 非空并调用 checkChangeMobile：getById → userMapper.selectByPrimaryKey(userId) 读 xhy_user，校验登录/手机号/用户/shId/现号 | WxUserController.changeMobile, xhy_user | 验证码为空或基础校验失败返回 HTTP 200、业务码 447 | `xhy-api/src/main/java/com/shy/wx/controller/WxUserController.java#L304-L311`, `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L781-L825` |
| 2 | 无条件（前置校验通过后执行） | 短信验证码校验：loginGuardService.verifySms(SmsCodeScene.MEMBER_CHANGE_MOBILE, mobile, verificationCode)，Redis 读锁定/验证码/错误次数键，失败抛 BizException | Redis 验证码键, LoginGuardService.verifySms | 锁定、过期、错误次数超限或验证码错误返回 HTTP 200、业务码由场景配置 | `xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L31-L62` |
| 3 | 无条件（前置校验通过后执行） | 查询占号账号：userService.getExistMobile(shId, mobile, currentUserId) → userMapper.selectByExampleLimitOne(example) 读取 xhy_user | xhy_user, userService.getExistMobile | 得到同租户下使用该手机号的其他账号（无则 null） | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L108` |
| 4 | 仅在 L798 if (mobileOwner != null) 时触发 | 解析占号账号阻塞身份 resolveBlockingIdentity：setMemberInfos 读会员/任职，expertInfoMapper.selectByExampleLimitOne(example) 读专家，命中身份抛 BizException | xhy_member, zp_expert_info, BizException | 有会员/任职/员工/专家身份时返回 HTTP 200、业务码 ERRNO_MOBILE_HAS_IDENTITY | `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L848-L879`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` |
| 5 | 仅在 L798 if (mobileOwner != null) 时触发 | 纯用户占号腾号：userService.logicDeleteById(mobileOwner.getId()) → userMapper.logicDeleteById(userId) 软删 xhy_user | xhy_user | 占号账号被逻辑删除，并触发 UserDeletedEvent | `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L881-L887`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L93-L107` |
| 6 | 仅在 L798 if (mobileOwner != null) 时触发 | 清理占号账号登录态：loginService.logout(userId) → loginMapper.deleteByExample(example) 删除 zp_login 中 userId 且 deleted=0 的登录行 | zp_login | 占号账号登录记录被物理删除 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginWriteServiceImpl.java#L107-L122` |
| 7 | 无条件（前置校验通过后执行） | 更新当前用户手机号：userService.updateById(updateUser) → userMapper.updateByPrimaryKeySelective(user) 写 xhy_user 的 mobile | xhy_user | 当前登录用户手机号更新为新号 | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L71` |
| 8 | 无条件（前置校验通过后执行） | 读取用户表单配置：formService.getGlobalFormConfig(shId) → formConfigMapper.selectByPrimaryKey(shId)（xhy_global_form_config），校验 userPool 非空 | xhy_global_form_config, formService.getGlobalFormConfig | 配置或 userPool 为空返回 HTTP 200、业务码 447（未找到用户表单配置！） | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38`, `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L814` |
| 9 | 仅在 L3738 if (exist == null) 时触发 | 保存用户资料池手机号答案：formService.saveUserFieldAnswer 中 answerMapper.insertSelective(formAnswer) 插入 xhy_form_answer | xhy_form_answer | shId+formId+recordId 无既有答案时新增一条表单答案 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3735-L3751` |
| 10 | 仅在 L3738 else !(exist == null) 时触发 | 已存在答案时 answerMapper.updateByPrimaryKeySelective(exist) 更新 xhy_form_answer 的 answer 与 update_time | xhy_form_answer | 覆盖既有用户资料池答案 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3735-L3751` |
| 11 | 无条件（前置校验通过后执行） | 清理短信验证码缓存：loginGuardService.clearSms 删除 lock/code/error 三键；返回 ResponseUtil.ok() | Redis 验证码键, ResponseUtil.ok | HTTP 200、业务码 0 | `xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L64-L68`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **db_write** `xhy_form_answer`：formService.saveUserFieldAnswer：exist==null 时 answerMapper.insertSelective(formAnswer) 插入，否则 answerMapper.updateByPrimaryKeySelective(exist) 更新用户资料池手机号答案（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3742`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3749`）
- **db_write** `xhy_user`：userService.updateById → userMapper.updateByPrimaryKeySelective(user) 更新当前用户 mobile；占号纯用户由 userMapper.logicDeleteById(userId) 逻辑删除（`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L71`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L101`）
- **db_write** `zp_login`：loginService.logout → loginMapper.deleteByExample(example) 按 userId + deleted=0 删除占号账号登录记录（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginWriteServiceImpl.java#L121`）
- **redis** `SMS 验证码键（lock/code/error 前缀）`：verifySms 读取锁定/验证码/错误次数键，失败时 set 锁定键、incr+expire 错误次数键；成功后 clearSms 删除三键（`xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L31-L62`, `xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L64-L68`）
- **transaction** `WxMyInfoService.updateMobile`：@Transactional(rollbackFor=Exception.class) 覆盖验码后腾号、改号、写表单答案、清缓存的整体事务边界（`xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L789`）
- **event** `UserDeletedEvent`：softDeleteOccupiedUser 内 logicDeleteById 触发 eventPublisher.publishEvent(new UserDeletedEvent(user.getShId(),userId))（`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L106`）

### 5.3 边界条件与异常分支

- 缺少必填请求参数 shId、mobile 或 verificationCode → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException 由 GlobeExceptionHandler 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`）
- verificationCode 为空白 → 返回 HTTP 200、业务码 447（请输入验证码！）（`xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L791`）
- currentUserId 为空（未登录） → 返回 HTTP 200、业务码 447（用户未登录！）（`xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L835`）
- mobile 为空白 → 返回 HTTP 200、业务码 447（请输入手机号！）（`xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L836`）
- 当前用户不存在或已注销（deleted=true） → 返回 HTTP 200、业务码 447（用户不存在或已注销！）（`xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L842`）
- shId 与用户所属商会不一致 → 返回 HTTP 200、业务码 447（商会信息不匹配！）（`xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L843`）
- 新手机号与当前手机号一致 → 返回 HTTP 200、业务码 447（新手机号与当前手机号一致！）（`xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L844`）
- 占号账号仍有会员/任职/员工/专家身份（blockingIdentity 非空） → 返回 HTTP 200、业务码 ERRNO_MOBILE_HAS_IDENTITY（该手机号账号存在X身份，不能更换，请联系秘书处。）（`xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L801`）

### 5.4 静态不可判定 / 待核实项

- ERRNO_MOBILE_HAS_IDENTITY 的具体数值及全局异常映射未在 digest 中给出。
- getExistMobile 的查询条件（是否排除当前 userId、deleted 口径）在被截断实现中未展开。
- LoginGuardService 各失败场景的码值与文案由 SmsCodeScene 配置决定，digest 未展开。
- 短信验证码 Redis key 前缀与 TTL 由 SmsCodeScene 动态生成，未给出具体值。
- saveUserFieldAnswer 中 resetAnswerMapKey 的字段映射逻辑在被截断方法中未展开。

### 5.5 静态确定性行为证据表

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
