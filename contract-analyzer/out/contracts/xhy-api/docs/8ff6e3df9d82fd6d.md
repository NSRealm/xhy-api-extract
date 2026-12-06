# `GET /mina/wx/dataSource/getDataById` — 根据id获取数据名称

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `8ff6e3df9d82fd6d` |
| 声明路径模板 | `/${minaCp.name}/wx/dataSource/getDataById` |
| 解析后路径 | `/mina/wx/dataSource/getDataById` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxDataSourceController#getDataById(java.lang.Integer,java.lang.Integer,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxDataSourceController.java#L36-L41` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：8） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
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
| `query` | `shId` | `java.lang.Integer` | 是 | - |  |
| `query` | `dataSourceType` | `java.lang.Integer` | 是 | - |  |
| `query` | `subjectId` | `java.lang.Long` | 是 | - |  |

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
      "type": [
        "string",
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：GET /mina/wx/dataSource/getDataById 用于会员端按数据源类型与 subjectId 获取数据名称：必填 query 参数 shId、dataSourceType、subjectId。鉴权为 mina_bearer_or_legacy（/mina/** 匿名准入、Bearer 令牌兜底，开发环境内网直连可按 shId 注入租户身份），并受请求签名与防重放等全局拦截器约束。流程为按 dataSourceType 经 SubjectSearchContext 取得 SubjectSearchHandler 策略实现（未注册类型抛 BizException），再由具体 Handler 返回名称（企业类型经 companyService.findById 查询企业名），最后以 ResponseUtil.ok(title) 返回；无写库、无 Feign 跨服务调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 接收 GET 请求绑定必填参数 shId、dataSourceType、subjectId，调用 dataSourceService.getDataById(shId, dataSourceType, subjectId) 进入数据源名称查询 | shId, dataSourceType, subjectId | 进入按数据源类型取名称的流程 | `xhy-api/src/main/java/com/shy/wx/controller/WxDataSourceController.java#L36-L41` |
| 2 | 无条件（前置校验通过后执行） | 调用 getSearchHandler(dataSourceType)，经 SubjectSearchEnum.getInstance(dataSourceType) 转换后执行 subjectSearchContext.getSubjectSearchHandler(subjectType)；当内部 map 不包含该类型 key 时抛出 BizException，提示“不支持搜索该类型” | SubjectSearchHandler, SubjectSearchEnum | 得到对应数据源的策略处理器；不支持的类型返回 HTTP 200 业务异常 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DataSourceServiceImpl.java#L40-L43`, `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/context/SubjectSearchContext.java#L46-L51` |
| 3 | 无条件（前置校验通过后执行） | 调用 searchHandler.getDataById(shId, subjectId)：企业类型由 CompanySearchHandler 经 companyService.findById(dataSourceId, false) 查询企业并返回 companyName，查不到返回 null；分类类型由 ClassificationSearchHandler 固定返回 null | XhyCompany, SubjectSearchHandler | 得到数据名称字符串或 null | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/abstracts/search/handler/CompanySearchHandler.java#L47-L51`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L28-L31`, `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/abstracts/search/handler/ClassificationSearchHandler.java#L43-L46` |
| 4 | 无条件（前置校验通过后执行） | 控制器将 Handler 返回的 title 直接交给 ResponseUtil.ok(title) 包装为统一响应体返回 | title | 返回 HTTP 200、业务码 0，data 为名称字符串或 null | `xhy-api/src/main/java/com/shy/wx/controller/WxDataSourceController.java#L39-L40` |

### 5.3 边界条件与异常分支

- 缺少必填 query 参数 shId、dataSourceType 或 subjectId → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException 经 GlobeExceptionHandler 转换）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- 参数类型无法转换（如 dataSourceType 非数字） → 返回 HTTP 200、业务码 445（MethodArgumentTypeMismatchException 分支）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- dataSourceType 未注册对应搜索类型（SubjectSearchContext 内部 map 不含该 key） → 返回 HTTP 200，抛出 BizException 提示“不支持搜索该类型”（digest 未给出业务码）（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/context/SubjectSearchContext.java#L48`）
- 企业类型且 subjectId 对应企业不存在 → 返回 HTTP 200、业务码 0，data 为 null（`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/abstracts/search/handler/CompanySearchHandler.java#L49-L50`）
- 分类类型（ClassificationSearchHandler） → 返回 HTTP 200、业务码 0，data 为 null（实现固定返回 null）（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/abstracts/search/handler/ClassificationSearchHandler.java#L43-L46`）

### 5.4 静态不可判定 / 待核实项

- 企业查询底层实现（companyQueryService.findById）未在 digest 展开，tablesRead 为空。
- SubjectSearchEnum 的枚举值与 dataSourceType 的映射关系未在切片中展开。
- 其它 SubjectSearchHandler 实现（如组织、党员等类型）未在切片展示，返回值随类型而异。
- BizException 的全局业务码映射未在 digest 给出。
- 请求签名与防重放等全局拦截器规则未在 digest 展开。

### 5.5 静态确定性行为证据表

- 数据库读写：未在静态调用闭包中检测到直接表操作。
**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `com.shy.common.exception.BizException` | `-` | L47 if (!map.containsKey(subjectType.getKey())) | `new BizException("不支持搜索该类型")` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/context/SubjectSearchContext.java#L48` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxDataSourceController#getDataById(java.lang.Integer,java.lang.Integer,java.lang.Long)` → `xhy-api/src/main/java/com/shy/wx/controller/WxDataSourceController.java#L36-L41`
- `[L1 service]` `com.shy.db.service.impl.DataSourceServiceImpl#getDataById(java.lang.Integer,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DataSourceServiceImpl.java#L45-L49`
- `[L2 service]` `com.shy.db.service.impl.DataSourceServiceImpl#getSearchHandler(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DataSourceServiceImpl.java#L40-L43`
- `[L2 component]` `com.shy.db.abstracts.search.handler.ClassificationSearchHandler#getDataById(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/abstracts/search/handler/ClassificationSearchHandler.java#L43-L46`
- `[L2 component]` `com.shy.db.abstracts.search.handler.CompanySearchHandler#getDataById(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/abstracts/search/handler/CompanySearchHandler.java#L47-L51`
- `[L3 component]` `com.shy.db.context.SubjectSearchContext#getSubjectSearchHandler(com.shy.common.enums.SubjectSearchEnum)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/context/SubjectSearchContext.java#L46-L51`
- `[L3 service]` `com.shy.db.service.impl.CompanyServiceImpl#findById(java.lang.Long,boolean)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L28-L31`
- `[L4 service]` `com.shy.db.service.CompanyQueryService#findById(java.lang.Long,boolean)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/CompanyQueryService.java#L24-L24`
