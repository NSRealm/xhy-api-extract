# `POST /admin/election/saveElection` — 修改选举

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `deb9fe8df43eabcb` |
| 声明路径模板 | `/admin/election/saveElection` |
| 解析后路径 | `/admin/election/saveElection` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminElectionController#saveElection(com.shy.db.entity.XhyElection)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminElectionController.java#L66-L71` |
| 行为复杂度 | `BRANCHED`（调用闭包方法数：6） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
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
| `body` | `election` | `com.shy.db.entity.XhyElection` | 是 | - |  |

#### 请求对象展开：`election` (`com.shy.db.entity.XhyElection`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `id` | `java.lang.Long` | 否 | - |  |
| `shId` | `java.lang.Integer` | 否 | - |  |
| `title` | `java.lang.String` | 否 | - | 选举主题 |
| `startTime` | `java.util.Date` | 否 | - | 开始时间 |
| `endTime` | `java.util.Date` | 否 | - | 结束时间 |
| `handSigned` | `java.lang.Boolean` | 否 | - | 是否开启手签 |
| `qrCode` | `java.lang.String` | 否 | - | 选举二维码 |
| `deleted` | `java.lang.Boolean` | 否 | - |  |
| `createTime` | `java.util.Date` | 否 | - |  |
| `updateTime` | `java.util.Date` | 否 | - |  |
| `isLimitUser` | `java.lang.Boolean` | 否 | - | 是否限制人员参与 |
| `sourceBizType` | `java.lang.String` | 否 | - |  |
| `sourceBizId` | `java.lang.Long` | 否 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 参数绑定或 @Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端新增/修改选举接口（POST /admin/election/saveElection），请求体为 @RequestBody @Validated XhyElection，管理端建议会以登录租户覆盖 body 的 shId。服务层按 election.id 是否为空二分：新增时校验 shId 非空、用 SequenceUtils 生成主键后 insertSelective 写入 xhy_election；修改时先按 id+shId 查询确认选举存在再 updateByPrimaryKeySelective 更新。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 接收 POST 请求，签名/防重放、令牌与 /admin 主体校验通过后解析 @RequestBody @Validated XhyElection，并由 TenantBodyShIdAdvice 用登录租户覆盖请求体 shId。 | XhyElection, shId | 得到待保存的选举实体（shId 已按登录租户校正） | `xhy-api/src/main/java/com/shy/admin/controller/AdminElectionController.java#L66-L71`, `xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L24-L28` |
| 2 | 仅在 L559 if (election.getId() == null) 成立时触发 | 执行 AssertUtils.error(election.getShId() == null, "shId不能为空")，shId 为空时抛 ValidateException 终止。 | XhyElection.shId | shId 非空则继续新增，否则返回业务码 447「shId不能为空」 | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L559-L560` |
| 3 | 仅在 L559 if (election.getId() == null) 成立时触发 | 调用 SequenceUtils.getLongSequence() 生成雪花风格主键并 election.setId(...)，时钟回拨时抛 RuntimeException。 | XhyElection.id | 新增记录获得唯一主键 | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L561`, `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L100-L125` |
| 4 | 仅在 L559 if (election.getId() == null) 成立时触发 | 调用 electionMapper.insertSelective(election) 将选举记录写入 xhy_election。 | xhy_election | xhy_election 新增一条选举记录 | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L562` |
| 5 | 仅在 L559 else !(election.getId() == null) 成立时触发 | 调用 getElectionByIdAndShId(id,shId)，内部执行 electionMapper.selectByPrimaryKeyWithTenant(electionId,shId) 查询 xhy_election；为空或已逻辑删除则 AssertUtils.error 抛异常。 | xhy_election | 选举存在则继续更新，否则返回业务码 447「选举不存在！」 | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L564`, `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L183` |
| 6 | 仅在 L559 else !(election.getId() == null) 成立时触发 | 调用 electionMapper.updateByPrimaryKeySelective(election) 按主键选择性更新 xhy_election 记录。 | xhy_election | xhy_election 记录被更新（仅更新非空字段） | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L565` |
| 7 | 无条件（前置校验通过后执行） | 返回 ResponseUtil.ok()，HTTP 200、业务码 0，无业务数据体。 | 响应体 | 前端收到保存成功响应 | `xhy-api/src/main/java/com/shy/admin/controller/AdminElectionController.java#L69-L70`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **db_write** `xhy_election`：新增分支 electionMapper.insertSelective(election)（L562）；修改分支 electionMapper.updateByPrimaryKeySelective(election)（L565），均写入 xhy_election（`xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L562`, `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L565`）

### 5.3 边界条件与异常分支

- 仅在 L559 if (election.getId() == null) 成立时触发，且请求体/租户校正后 shId 仍为空 → 返回 HTTP 200、业务码 447，提示「shId不能为空」（`xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L560`）
- 仅在 L559 else !(election.getId() == null) 成立时触发，且按 id+shId 查不到选举或已逻辑删除 → 返回 HTTP 200、业务码 447，提示「选举不存在！」（`xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L564`）
- 仅在 L102 if (nowTime < lastStamp) 成立时触发（新增分支生成主键时系统时钟回拨） → 返回 HTTP 200，抛出 RuntimeException「Clock moved backwards. Refusing to generate id」（`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L102-L103`）

### 5.4 静态不可判定 / 待核实项

- @Validated 对请求体字段的校验失败错误码未在 responses 中给出，实际映射（443/445/447）未确定。
- TenantBodyShIdAdvice 的租户覆盖是否仅对实现 TenantShIdBody/@KeepBodyShId 的实体生效，XhyElection 是否在其覆盖范围内未在切片中确认。
- election.getShId() 为空的判断发生在租户覆盖之后，覆盖逻辑对 shId 的实际影响未完全确定。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `xhy_election` | L559 if (election.getId() == null) | `electionMapper.insertSelective(election)` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L562` |
| `write` (DML) | `xhy_election` | L559 else !(election.getId() == null) | `electionMapper.updateByPrimaryKeySelective(election)` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L565` |
| `read` (SELECT) | `xhy_election` | L559 else !(election.getId() == null) | `electionMapper.selectByPrimaryKeyWithTenant(electionId,shId)` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L183` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L559 if (election.getId() == null) | `AssertUtils.error(election.getShId() == null,"shId不能为空")` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L560` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L559 else !(election.getId() == null) | `AssertUtils.error(getElectionByIdAndShId(election.getId(),election.getShId()) == null,"选举不存在！")` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L564` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminElectionController#saveElection(com.shy.db.entity.XhyElection)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminElectionController.java#L66-L71`
- `[L1 service]` `com.shy.db.service.impl.ElectionServiceImpl#saveElection(com.shy.db.entity.XhyElection)` → `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L557-L567`
- `[L2 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`（条件：`L559 if (election.getId() == null)`）
- `[L2 service]` `com.shy.db.service.impl.ElectionServiceImpl#getElectionByIdAndShId(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L178-L189`（条件：`L559 else !(election.getId() == null)`）
- `[L3 other]` `com.shy.common.util.SequenceUtils#getNowTime()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171`（条件：`L559 if (election.getId() == null)`）
- `[L3 other]` `com.shy.common.util.SequenceUtils#getNextMill()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167`（条件：`L110 if (sequence == 0L)`）
