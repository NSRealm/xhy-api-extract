# `POST /mina/suggest/commit` — commit

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `f334d8d3ee42cfbb` |
| 声明路径模板 | `/${minaCp.name}/suggest/commit` |
| 解析后路径 | `/mina/suggest/commit` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxMemberSuggestController#commit(com.shy.db.entity.ZpMemberSuggest)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxMemberSuggestController.java#L25-L29` |
| 行为复杂度 | `BRANCHED`（调用闭包方法数：5） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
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
| `modelAttribute` | `suggest` | `com.shy.db.entity.ZpMemberSuggest` | 否 | - |  |

#### 请求对象展开：`suggest` (`com.shy.db.entity.ZpMemberSuggest`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `id` | `java.lang.Long` | 否 | - |  |
| `shId` | `java.lang.Integer` | 是 | NotNull |  |
| `userId` | `java.lang.Long` | 是 | NotNull |  |
| `suggest` | `java.lang.String` | 是 | NotBlank |  |
| `createTime` | `java.util.Date` | 否 | - |  |
| `updateTime` | `java.util.Date` | 否 | - |  |
| `deleted` | `java.lang.Boolean` | 否 | - |  |
| `username` | `java.lang.String` | 否 | - |  |
| `jobName` | `java.lang.String` | 否 | - |  |
| `companyName` | `java.lang.String` | 否 | - |  |
| `companyJob` | `java.lang.String` | 否 | - |  |
| `mobile` | `java.lang.String` | 否 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 参数绑定或 @Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：会员端意见反馈提交接口：POST /mina/suggest/commit，以 @Validated 绑定 modelAttribute 形式的 ZpMemberSuggest；/mina/** 会员端匿名/租户鉴权、全局 IP+URI 频控与请求签名等横切规则生效。服务层用 SequenceUtils 生成全局唯一 ID，补齐 createTime/updateTime 后 insertSelective 写入 zp_member_suggest，全程无读库、无远程调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（请求进入控制器后执行） | 以 modelAttribute 方式绑定并 @Validated 校验 ZpMemberSuggest 参数 | POST /mina/suggest/commit, ZpMemberSuggest | 参数进入服务层 | `xhy-api/src/main/java/com/shy/wx/controller/WxMemberSuggestController.java#L25-L29` |
| 2 | 无条件（前置校验通过后执行） | 设置 suggest.createTime 与 suggest.updateTime 为当前时间 | ZpMemberSuggest.createTime/updateTime | 反馈记录时间字段就绪 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSuggestServiceImpl.java#L41-L47` |
| 3 | 无条件（前置校验通过后执行） | SequenceUtils.getLongSequence() 生成雪花风格全局唯一 ID 并覆盖 suggest.id；系统时钟回拨时抛 RuntimeException | SequenceUtils.getLongSequence, ZpMemberSuggest.id | 得到唯一 long 型 ID；时钟回拨（nowTime < lastStamp）时抛出 Clock moved backwards 异常 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSuggestServiceImpl.java#L41-L47`, `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125` |
| 4 | 无条件（前置校验通过后执行） | memberSuggestMapper.insertSelective(suggest) 写入 zp_member_suggest | zp_member_suggest | 反馈记录落库；insertSelective 返回值未校验，失败时抛持久层异常 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSuggestServiceImpl.java#L46` |
| 5 | 无条件（请求流程末尾执行） | 返回 ResponseUtil.ok() | HTTP 响应 | 返回 HTTP 200、业务码 0 | `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **db_write** `zp_member_suggest`：memberSuggestMapper.insertSelective(suggest) 插入一条会员意见反馈，id 由 SequenceUtils.getLongSequence() 生成（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSuggestServiceImpl.java#L46`）

### 5.3 边界条件与异常分支

- 系统时钟回拨导致 nowTime < lastStamp → 抛出 RuntimeException“Clock moved backwards. Refusing to generate id”，接口失败（digest responses 未给出该分支业务码）（`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103`）
- 客户端在参数中传入 id → id 被服务端生成的 ID 覆盖后写入，客户端传入值不生效（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSuggestServiceImpl.java#L41-L47`）
- 同一毫秒内并发获取 ID，序列号已用尽 → getNextMill 自旋等待到下一毫秒后再生成，请求被短暂阻塞（`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`, `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167`）

### 5.4 静态不可判定 / 待核实项

- @Validated 未指定校验分组，ZpMemberSuggest 的校验注解与校验失败响应码未在 digest responses 中给出
- insertSelective 返回值未校验，落库失败时的异常映射未静态确认
- 若请求以 JSON body 提交，modelAttribute 绑定依赖 RequestBodyFilter 细节，未展开核验

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `zp_member_suggest` | 无条件 | `memberSuggestMapper.insertSelective(suggest)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSuggestServiceImpl.java#L46` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxMemberSuggestController#commit(com.shy.db.entity.ZpMemberSuggest)` → `xhy-api/src/main/java/com/shy/wx/controller/WxMemberSuggestController.java#L25-L29`
- `[L1 service]` `com.shy.db.service.impl.MemberSuggestServiceImpl#commit(com.shy.db.entity.ZpMemberSuggest)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSuggestServiceImpl.java#L41-L47`
- `[L2 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`
- `[L3 other]` `com.shy.common.util.SequenceUtils#getNowTime()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171`
- `[L3 other]` `com.shy.common.util.SequenceUtils#getNextMill()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167`（条件：`L110 if (sequence == 0L)`）
