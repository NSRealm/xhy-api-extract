# `GET /superAdmin/api/bindTester` — bindTester

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-super-admin` (`xhy-super-admin`, 端口 `8088`) |
| 路由 ID | `ebb0f4cbf58d52cd` |
| 声明路径模板 | `/superAdmin/api/bindTester` |
| 解析后路径 | `/superAdmin/api/bindTester` |
| 访问边界 | 超管主体（isAdmin ≥ 2） |
| 处理方法 | `com.shy.superAdmin.controller.SuperWxMaController#bindTester(java.lang.Integer,java.lang.String,java.lang.String)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperWxMaController.java#L1000-L1017` |
| 行为复杂度 | `SIMPLE_CRUD`（调用闭包方法数：3） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-superadmin` | 已登录主体的 isAdmin 必须 ≥ 2（销售 2、超级管理员 3、技术支持 4），普通管理员（1）不可进入。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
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
| `query` | `shId` | `java.lang.Integer` | 是 | - |  |
| `query` | `appId` | `java.lang.String` | 是 | - |  |
| `query` | `wechatId` | `java.lang.String` | 是 | - |  |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：超管端为小程序绑定体验者并记录到数据库（需超管端认证）。先调用微信 SDK 的 wxMaService.bindTester(wechatId) 完成微信端绑定，再生成 UUID 主键并将绑定信息插入 `zp_open_tester` 表，最后返回成功响应。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | GET /superAdmin/api/bindTester 请求通过 Bearer/内网免登认证及超管端主体校验后到达 | 接收必填查询参数 shId、appId、wechatId，通过 wxOpenService.getWxOpenComponentService().getWxMaServiceByAppid(appId) 获取小程序服务实例并打印绑定日志 | SuperWxMaController#bindTester, WxOpenMaService | 取得对应 appId 的 WxOpenMaService 实例 | `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperWxMaController.java#L1000-L1004` |
| 2 | 获取 WxOpenMaService 实例后 | 调用 wxMaService.bindTester(wechatId) 向微信开放平台绑定体验者微信号 | WxOpenMaService#bindTester | 完成微信端体验者绑定（若失败则直接抛出 WxErrorException） | `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperWxMaController.java#L1005` |
| 3 | wxMaService.bindTester(wechatId) 成功返回后 | 构建 ZpOpenTester 实体（填充 shId、appId、wechatId、addTime、deleted=false 及 UUIDGen.getUUID() 生成的 32 位主键），调用 wxOpenApiService.addTester(tester) 执行 openTesterMapper.insert(tester) 将绑定记录写入 `zp_open_tester` 表 | `zp_open_tester`, WxOpenApiServiceImpl#addTester | 在 `zp_open_tester` 表持久化体验者绑定记录 | `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperWxMaController.java#L1007-L1015`, `xhy-common/src/main/java/com/shy/common/util/UUIDGen.java#L16-L18`, `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/impl/WxOpenApiServiceImpl.java#L127-L130` |
| 4 | 数据库插入完成且未抛出异常 | 调用 ResponseUtil.ok() 返回成功响应 | SuperWxMaController#bindTester | 返回 HTTP 200 / businessCode 0 | `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperWxMaController.java#L1016` |

### 5.2 副作用汇总

- **external_http** `WxOpenMaService#bindTester`：调用 wxMaService.bindTester(wechatId) 向微信开放平台绑定指定微信号为小程序体验者（`xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperWxMaController.java#L1003-L1005`）
- **db_write** ``zp_open_tester``：调用 wxOpenApiService.addTester(tester) 执行 openTesterMapper.insert(tester)，向 `zp_open_tester` 表插入一条包含 shId、appId、wechatId、addTime、deleted=false 与 32 位 UUID 主键的新记录（`xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperWxMaController.java#L1007-L1015`, `xhy-common/src/main/java/com/shy/common/util/UUIDGen.java#L16-L18`, `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/impl/WxOpenApiServiceImpl.java#L127-L130`）

### 5.3 边界条件与异常分支

- 缺少必填请求参数 shId、appId、wechatId 或 shId 类型转换失败（含 shId 为空白串被转为 null 的情形） → 触发 Spring 参数绑定/校验异常，根据响应静态事实由全局异常处理器返回 HTTP 200 / businessCode 443（缺失）或 445（类型转换/校验失败）（`xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperWxMaController.java#L1001`）
- wxMaService.bindTester(wechatId) 抛出 WxErrorException → 中断执行并向控制器外抛出 WxErrorException，不会写入 `zp_open_tester` 表（`xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperWxMaController.java#L1001-L1005`）
- openTesterMapper.insert(tester) 发生数据库异常 → 虽然源码 L1014 注释写明“插入异常不影响返回结果”，但实际代码并未对 addTester 调用加 try-catch，异常将直接向上抛出（`xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperWxMaController.java#L1014-L1015`, `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/impl/WxOpenApiServiceImpl.java#L128-L130`）

### 5.4 静态不可判定 / 待核实项

- wxOpenService.getWxOpenComponentService().getWxMaServiceByAppid 与 wxMaService.bindTester 的微信 SDK 内部实现未在切片中展开。
- 全局异常处理器对 WxErrorException 及数据库插入异常的响应码映射未在切片中展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `zp_open_tester` | 无条件 | `openTesterMapper.insert(tester)` | `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/impl/WxOpenApiServiceImpl.java#L129` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.superAdmin.controller.SuperWxMaController#bindTester(java.lang.Integer,java.lang.String,java.lang.String)` → `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperWxMaController.java#L1000-L1017`
- `[L1 other]` `com.shy.common.util.UUIDGen#getUUID()` → `xhy-common/src/main/java/com/shy/common/util/UUIDGen.java#L16-L18`
- `[L1 service]` `com.shy.db.service.impl.WxOpenApiServiceImpl#addTester(com.shy.db.entity.ZpOpenTester)` → `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/impl/WxOpenApiServiceImpl.java#L127-L130`
