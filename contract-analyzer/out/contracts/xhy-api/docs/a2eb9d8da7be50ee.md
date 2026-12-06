# `POST /mina/wx/CosInfo/insertCosInfo` — insertCosInfo

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `a2eb9d8da7be50ee` |
| 声明路径模板 | `/${minaCp.name}/wx/CosInfo/insertCosInfo` |
| 解析后路径 | `/mina/wx/CosInfo/insertCosInfo` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxCosInfoController#insertCosInfo(com.shy.db.dto.CosInfoDto)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxCosInfoController.java#L19-L24` |
| 行为复杂度 | `BRANCHED`（调用闭包方法数：6） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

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
| 100 | `idempotent` | `aop.idempotent` | 执行期间通过 Redis SETNX 实现并发互斥；抢锁失败立即拒绝，方法执行完毕（无论正常返回还是抛出异常）在 finally 中立即删除 Redis 锁键，不做完成后冷却窗口。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `body` | `dto` | `com.shy.db.dto.CosInfoDto` | 是 | - |  |

#### 请求对象展开：`dto` (`com.shy.db.dto.CosInfoDto`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `shId` | `java.lang.Integer` | 否 | - |  |
| `lastModified` | `java.util.Date` | 否 | - |  |
| `storageSize` | `java.lang.Long` | 否 | - |  |
| `url` | `java.lang.String` | 是 | NotBlank |  |
| `fileName` | `java.lang.String` | 否 | - |  |
| `modType` | `java.lang.Byte` | 否 | - |  |
| `refId` | `java.lang.Long` | 否 | - |  |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：会员端上报 COS 资源元数据接口。请求经 /mina/** 匿名准入、Bearer 令牌、请求签名与 @Idempotent(uniqSufIdx={0}) 幂等锁等横切校验，以请求体 CosInfoDto 入参；先解析 url 中的 shy/ 路径与文件后缀，后缀非空时向 zp_cos_info 插入一条资源记录，若为视频后缀则再向 zp_cos_video 插入一条视频记录，最后返回空成功响应。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 接收 @RequestBody @Valid CosInfoDto dto，并受 @Idempotent(uniqSufIdx={0}) 幂等锁保护防重复提交 | CosInfoDto, @Idempotent 幂等锁 | 参数校验通过且未重复提交后进入业务处理 | `xhy-api/src/main/java/com/shy/wx/controller/WxCosInfoController.java#L20-L22` |
| 2 | 无条件（前置校验通过后执行） | 调用 getCosPath(dto.getUrl()) 解析 COS 路径：url 为空或不含 shy/ 时返回 null，否则裁剪出以 shy/ 开头的路径 | cosUrl | cosUrl 为 null 时后续不再落库，直接返回成功 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CosInfoServiceImpl.java#L310-L317` |
| 3 | 仅在 L70 if (imgSuffix != null) 成立时触发 | checkFileTypeByUrl 取后缀并用 getResourceTypeByUrl 归类，构造 ZpCosInfo（url、urlHash、createTime、updateTime、suffix 等）后调用 zpCosInfoMapper.insert(zpCosInfo) 写入 zp_cos_info | zp_cos_info | 新增一条资源元数据记录 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CosInfoServiceImpl.java#L71-L83`, `xhy-common/src/main/java/com/shy/common/util/FileUtils.java#L86-L91` |
| 4 | 仅在 L85 if (Arrays.asList(FileUtils.VIDEO_SUFFIXES).contains(imgSuffix.toUpperCase())) 成立时触发 | 构造 ZpCosVideo（resourceType=VIDEO、url、urlHash、suffix、createTime、updateTime 等）后调用 zpCosVideoMapper.insert(video) 写入 zp_cos_video | zp_cos_video | 视频类资源额外新增一条视频记录 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CosInfoServiceImpl.java#L86-L97` |
| 5 | 无条件（前置校验通过后执行） | 调用 ResponseUtil.ok() 返回空成功响应 | 响应体 | 返回 HTTP 200、业务码 0，data 为空 | `xhy-api/src/main/java/com/shy/wx/controller/WxCosInfoController.java#L23`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **db_write** `zp_cos_info`：zpCosInfoMapper.insert(zpCosInfo) 插入资源元数据，仅在 L70 if (imgSuffix != null) 分支执行（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CosInfoServiceImpl.java#L83`）
- **db_write** `zp_cos_video`：zpCosVideoMapper.insert(video) 插入视频记录，仅在 L85 if (Arrays.asList(FileUtils.VIDEO_SUFFIXES).contains(imgSuffix.toUpperCase())) 分支执行（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CosInfoServiceImpl.java#L97`）

### 5.3 边界条件与异常分支

- dto.url 为空或不包含 shy/ → getCosPath 返回 null，不写库，仍返回 HTTP 200、业务码 0（空成功）（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CosInfoServiceImpl.java#L310-L312`, `xhy-api/src/main/java/com/shy/wx/controller/WxCosInfoController.java#L23`）
- cosUrl 无扩展名（checkFileTypeByUrl 返回 null） → 跳过 zp_cos_info 与 zp_cos_video 写入，返回 HTTP 200、业务码 0（`xhy-common/src/main/java/com/shy/common/util/FileUtils.java#L87-L89`, `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CosInfoServiceImpl.java#L70`）
- 同一 uniqSufIdx 的请求在幂等锁有效期内重复提交 → 重复请求被 @Idempotent 切面拦截，不再执行后续落库逻辑（具体响应由切面实现决定）（`xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L64`, `xhy-common/src/main/java/com/shy/common/annotation/Idempotent.java#L28-L48`）

### 5.4 静态不可判定 / 待核实项

- CosInfoDto 各字段与 ZpCosInfo、ZpCosVideo 的映射依赖 BeanUtil.copyProperties，未在静态事实中逐字段展开。
- 幂等锁的 key 组成与过期时间由 IdempotentAspect/IdempotentKeyUtil 内部逻辑决定，摘要仅按注解声明说明。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `zp_cos_info` | L70 if (imgSuffix != null) | `zpCosInfoMapper.insert(zpCosInfo)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CosInfoServiceImpl.java#L83` |
| `write` (DML) | `zp_cos_video` | L85 if (Arrays.asList(FileUtils.VIDEO_SUFFIXES).contains(imgSuffix.toUpperCase())) | `zpCosVideoMapper.insert(video)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CosInfoServiceImpl.java#L97` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxCosInfoController#insertCosInfo(com.shy.db.dto.CosInfoDto)` → `xhy-api/src/main/java/com/shy/wx/controller/WxCosInfoController.java#L19-L24`
- `[L1 service]` `com.shy.db.service.impl.CosInfoServiceImpl#insertCosInfo(com.shy.db.dto.CosInfoDto)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CosInfoServiceImpl.java#L64-L101`
- `[L2 service]` `com.shy.db.service.impl.CosInfoServiceImpl#getCosPath(java.lang.String)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CosInfoServiceImpl.java#L309-L318`
- `[L2 other]` `com.shy.common.util.FileUtils#checkFileTypeByUrl(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/FileUtils.java#L80-L91`（条件：`L67 if (cosUrl != null)`）
- `[L2 other]` `com.shy.common.util.FileUtils#getResourceTypeByUrl(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/FileUtils.java#L93-L108`（条件：`L70 if (imgSuffix != null)`）
- `[L3 other]` `com.shy.common.util.FileUtils#getExt(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/FileUtils.java#L110-L113`（条件：`L67 if (cosUrl != null)`）
