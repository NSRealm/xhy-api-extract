# `POST /mms/activity_user/draw` — draw

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `41aefae648cf17ae` |
| 声明路径模板 | `/mms/activity_user/draw` |
| 解析后路径 | `/mms/activity_user/draw` |
| 访问边界 | 普通 Bearer 令牌（Redis 会话） |
| 处理方法 | `com.shy.mms.controller.MmsActivityUserController#draw(java.lang.Long,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/mms/controller/MmsActivityUserController.java#L191-L195` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：7） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 50 | `dataMasking` | `masking.desensitization-data` | 当处理器方法或类标注 @DesensitizationData 时，在 preHandle 开启 ThreadLocal 脱敏开关，响应 JSON 序列化阶段由 DesensitizationSerialize 对标注 @Desensitization 的 String 字段按类型脱敏，afterCompletion 清理上下文。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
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
| `requestUser` | `auth.user` | 是 | `java.lang.Long` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（5 处） |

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
        "integer",
        "null"
      ]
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：POST /mms/activity_user/draw 为活动报名用户抽签，需 Bearer 令牌并经 @RequestUser 注入当前用户 ID。先读 xhy_sign_up_user 校验记录存在、操作人为报名人本人且未抽过签，再按报名总人数随机生成不重复抽签号（Redisson 分布式锁 + Redis Set 去重，号段用尽或重试超限抛 447），最后 updateByPrimaryKeySelective 写回 drawNo 与签到状态并返回抽签号。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | @RequestParam 接收必填 signUserId，@RequestUser 注入 requestUser（当前登录用户 ID） | signUserId, requestUser | 缺参返回 443，参数类型错误返回 445 | `xhy-api/src/main/java/com/shy/mms/controller/MmsActivityUserController.java#L191-L193` |
| 2 | 无条件（前置校验通过后执行） | 读取 xhy_sign_up_user：signUpUserMapper.selectByPrimaryKey(signUserId) | xhy_sign_up_user | 记录不存在抛 ValidateException（447，"参数错误-938"） | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2212-L2214` |
| 3 | 无条件（前置校验通过后执行） | 校验操作人：requestUser 为空或与 signUpUser.getUserId() 不等则拒绝 | requestUser, userId | 抛 ValidateException（447，"无权操作他人的报名记录！"） | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2216-L2218` |
| 4 | 无条件（前置校验通过后执行） | 校验未抽签：signUpUser.getDrawNo() > 0 则拒绝重复抽签 | drawNo | 抛 ValidateException（447，"您已抽签，请勿重复操作！"） | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2220-L2221` |
| 5 | 无条件（前置校验通过后执行） | 读取报名总人数 signUpUserMapper.getRegistrationNum(shId,suId)（xhy_sign_up_user），并比较 redisUtil.sGetSetSize(key) 与 registrationCount | xhy_sign_up_user, Redis Set ACTIVITY_DRAW | 已发号码数 >= 报名总人数时抛 ValidateException（447，"抽签号已用完！"） | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2226-L2228`, `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L926-933` |
| 6 | 无条件（前置校验通过后执行） | 加锁去重：redisUtil.getLock(Constants.CONTRIBUTE_LOCK+key) 加 Redisson 锁，while sHasKey 重抽，randomTimes 超过 maxDrawTimes（registrationCount*registrationCount）则失败 | Redisson lock, Redis Set ACTIVITY_DRAW | 抛 ValidateException（447，"抽签失败，请稍后重试！"）或得到未被占用的 drawNo | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2235-L2245`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L650-L651` |
| 7 | 无条件（前置校验通过后执行） | redisUtil.sSet(key, drawNo) 将抽签号写入 Redis Set，finally 中 lock.unlock() 释放锁 | Redis Set ACTIVITY_DRAW | 抽签号在 Redis set 中占位，避免并发重复 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2246-L2250`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L435-L441` |
| 8 | 无条件（前置校验通过后执行） | 更新 xhy_sign_up_user：signUpUserMapper.updateByPrimaryKeySelective(signUpUser) 写入 drawNo、updateTime、checkTime、checkStatus=1 后返回 drawNo | xhy_sign_up_user, drawNo | 返回 HTTP 200、业务码 0，data 为抽签号；数据库无事务包裹 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2252-L2258` |

### 5.2 副作用汇总

- **db_write** `xhy_sign_up_user`：signUpUserMapper.updateByPrimaryKeySelective(signUpUser)（SignUpRegistrationServiceImpl#L2256）写 drawNo/updateTime/checkTime/checkStatus（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2256`）
- **redis** `Redis: ACTIVITY_DRAW+suId（Set） / CONTRIBUTE_LOCK+key（Redisson 锁）`：sGetSetSize、sHasKey 判重，sSet(drawNo) 占位，getLock 加分布式锁，sGetSetSize 校验号段容量（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2227`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2247`）

### 5.3 边界条件与异常分支

- 缺少必填参数 signUserId → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- signUserId 参数类型转换失败 → 返回 HTTP 200、业务码 445（MethodArgumentTypeMismatchException 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- signUserId 对应报名记录不存在 → 返回 HTTP 200、业务码 447，消息"参数错误-938"（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2213-L2214`）
- requestUser 为空或与报名记录 userId 不一致 → 返回 HTTP 200、业务码 447，消息"无权操作他人的报名记录！"（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2217-L2218`）
- 该报名记录 drawNo 已大于 0（已抽签） → 返回 HTTP 200、业务码 447，消息"您已抽签，请勿重复操作！"（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2220-L2221`）
- Redis Set 中已发抽签号数量 >= 报名总人数 → 返回 HTTP 200、业务码 447，消息"抽签号已用完！"（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2227-L2228`）
- 重试次数 randomTimes 超过 registrationCount*registrationCount 仍未取到空号 → 返回 HTTP 200、业务码 447，消息"抽签失败，请稍后重试！"（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2242-L2243`）
- @RequestUser 注入时登录上下文缺失（NoAuthorityException） → 返回 HTTP 200、业务码 426（上下文注入缺失映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）

### 5.4 静态不可判定 / 待核实项

- 抽签号唯一性仅靠 Redis Set + Redisson 锁保证，数据库未见唯一约束，异常中断可能残留已占号
- getRegistrationNum 的 SQL 统计口径依赖 XhySignUpUserMapper.xml，未展开逐行核对
- 本方法未见 @Transactional，抽签号写入 Redis 与数据库更新之间的一致性未静态证实

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_sign_up_user` | 无条件 | `signUpUserMapper.selectByPrimaryKey(signUserId)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2212` |
| `read` (SELECT) | `xhy_sign_up_user` | 无条件 | `signUpUserMapper.getRegistrationNum(signUpUser.getShId(),signUpUser.getSuId())` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2226` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L926-933` |
| `write` (DML) | `xhy_sign_up_user` | 无条件 | `signUpUserMapper.updateByPrimaryKeySelective(signUpUser)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2256` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L2213 if (signUpUser == null) | `new ValidateException("参数错误-938")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2214` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L2217 if (requestUser == null \|\| !Objects.equals(signUpUser.getUserId(),requestUser)) | `new ValidateException("无权操作他人的报名记录！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2218` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L2220 if (signUpUser.getDrawNo() > 0) | `new ValidateException("您已抽签，请勿重复操作！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2221` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L2227 if (redisUtil.sGetSetSize(key) >= registrationCount) | `new ValidateException("抽签号已用完！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2228` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L2242 if (randomTimes++ > maxDrawTimes) | `new ValidateException("抽签失败，请稍后重试！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2243` |

- **事件 / Redis / MQ 交互**：`sGetSetSize` (`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2227`); `getLock` (`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2235`); `sHasKey` (`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2239`); `sGetSetSize` (`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2239`); `sSet` (`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2247`); `opsForSet` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L500`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L504`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L504`); `getLock` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L651`); `opsForSet` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L421`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.mms.controller.MmsActivityUserController#draw(java.lang.Long,java.lang.Long)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsActivityUserController.java#L191-L195`
- `[L1 service]` `com.shy.db.service.impl.SignUpUserServiceImpl#draw(java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L629-L632`
- `[L2 service]` `com.shy.db.service.impl.SignUpRegistrationServiceImpl#draw(java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2210-L2259`
- `[L3 other]` `com.shy.common.util.RedisUtil#sGetSetSize(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L492-L506`
- `[L3 other]` `com.shy.common.util.RedisUtil#getLock(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L645-L652`
- `[L3 other]` `com.shy.common.util.RedisUtil#sHasKey(java.lang.String,java.lang.Object)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L412-L427`
- `[L3 other]` `com.shy.common.util.RedisUtil#sSet(java.lang.String,java.lang.Object[])` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L429-L443`
