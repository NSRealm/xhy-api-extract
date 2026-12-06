# `GET /mina/wx/album/getAlbumTypeList` — getAlbumTypeList

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `ed4f7d1dbbfe7d8c` |
| 声明路径模板 | `/${minaCp.name}/wx/album/getAlbumTypeList` |
| 解析后路径 | `/mina/wx/album/getAlbumTypeList` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxAlbumController#getAlbumTypeList(java.lang.Integer,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxAlbumController.java#L78-L85` |
| 行为复杂度 | `SIMPLE_CRUD`（调用闭包方法数：5） |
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
| `query` | `type` | `java.lang.Integer` | 否 | - |  |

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
      "additionalProperties": true,
      "x-observedMapKeys": [
        "list",
        "total"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：会员端相册分类标签列表接口（GET /mina/wx/album/getAlbumTypeList）。/mina/** 匿名准入并叠加 Bearer 令牌/开发环境内网免登，且需通过请求签名校验，必填 query 参数 shId。先查 xhy_classification 的 ALBUM 类型分类，再查 zp_album 相册按 tagId 分组，仅返回存在相册的分类与总数，全程只读、无写库与 Feign 调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 接收必填 query 参数 shId 与可选 type，经鉴权、签名横切后调用 albumService.getAlbumTagList(shId, type)，其中先执行 classificationService.getListByType(shId, ALBUM, null)。 | xhy_classification | classificationMapper.selectByExample(example) 返回该租户 ALBUM 类型、deleted=0 的分类，按 sort_order asc, id 排序。 | `xhy-api/src/main/java/com/shy/wx/controller/WxAlbumController.java#L78-L80`, `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L59` |
| 2 | 无条件（前置校验通过后执行） | 调用 selectList(shId, null, type, null, null, null)，执行 albumMapper.selectByExample(example) 查询相册：shId、deleted=0，type 非空时追加 type 条件，按 shooting_time desc。 | zp_album | 返回该租户未删除的相册列表，可按入参 type 过滤，按拍摄时间倒序。 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumServiceImpl.java#L480`, `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumServiceImpl.java#L101` |
| 3 | 无条件（前置校验通过后执行） | 内存过滤：剔除 tagId 为 null 的相册并再次按 type 过滤，按 tagId 分组得到 tagIds，用 tagIds 过滤分类列表，仅保留至少挂有一个相册的分类。 | xhy_classification, zp_album | 得到最终分类标签列表 tagList。 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumServiceImpl.java#L481-L488` |
| 4 | 无条件（前置校验通过后执行） | 控制器组装 Map：list=tagList、total=tagList.size()，调用 ResponseUtil.ok(map) 返回。 | 响应体 list/total | 返回 HTTP 200、业务码 0 的 JSON：{list:[分类], total:分类数量}。 | `xhy-api/src/main/java/com/shy/wx/controller/WxAlbumController.java#L81-L84`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.3 边界条件与异常分支

- 缺少必填 query 参数 shId → 返回 HTTP 200、业务码 443（缺少必填请求参数）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- shId 或 type 传入非整数，参数类型转换失败 → 返回 HTTP 200、业务码 445（参数类型或绑定校验失败）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- 该租户下无相册，或相册均未打 tagId → 返回 HTTP 200、业务码 0，list 为空数组、total=0（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumServiceImpl.java#L485-L488`）
- type 非空但没有相册匹配该 type → 返回 HTTP 200、业务码 0，list 为空数组、total=0（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumServiceImpl.java#L482-L484`）

### 5.4 静态不可判定 / 待核实项

- ClassificationTypeEnum.ALBUM 的具体 type 取值未在 digest 中给出。
- 分类查询未传 isShow，公开状态是否参与过滤无法静态确认。
- 请求签名校验失败时的 HTTP 状态与业务码未在 digest 中给出。
- 内网免登按 shId 注入租户身份的判定细节依赖 IpUtil 实现，未展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_album` | 无条件 | `albumMapper.selectByExample(example)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumServiceImpl.java#L101` |
| `read` (SELECT) | `xhy_classification` | 无条件 | `classificationMapper.selectByExample(example)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L59` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxAlbumController#getAlbumTypeList(java.lang.Integer,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/wx/controller/WxAlbumController.java#L78-L85`
- `[L1 service]` `com.shy.db.service.impl.AlbumServiceImpl#getAlbumTagList(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumServiceImpl.java#L477-L489`
- `[L2 service]` `com.shy.db.service.impl.ClassificationServiceImpl#getListByType(java.lang.Integer,java.lang.Integer,java.lang.Boolean)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L38-L41`
- `[L2 service]` `com.shy.db.service.impl.AlbumServiceImpl#selectList(int,java.lang.Integer,java.lang.Integer,java.lang.Boolean,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumServiceImpl.java#L82-L102`
- `[L3 service]` `com.shy.db.service.impl.ClassificationServiceImpl#getListByType(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Boolean,java.lang.String,java.lang.String)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L43-L60`
