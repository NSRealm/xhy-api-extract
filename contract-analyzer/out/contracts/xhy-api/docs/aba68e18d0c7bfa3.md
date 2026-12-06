# `GET /pcWeb/album/photos` — photos

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `aba68e18d0c7bfa3` |
| 声明路径模板 | `/pcWeb/album/photos` |
| 解析后路径 | `/pcWeb/album/photos` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.shy.pcWeb.controller.PcAlbumController#photos(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/pcWeb/controller/PcAlbumController.java#L45-L50` |
| 行为复杂度 | `SIMPLE_CRUD`（调用闭包方法数：3） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 1 | `authentication` | `auth.ignore-path` | 命中白名单的请求不进入 Spring Security 过滤链，不需要 Authorization，也不做管理端主体类型校验；即使带了令牌也不会被解析到 SecurityContext。 |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 80 | `paramInjection` | `param.domain-mapping-api` | 为 xhy-api 官网接口标注 @DomainMapping 的形参自动解析所属租户 shId（Integer）或站点配置（WebDomainSiteBo）：生产环境依据请求来源域名经 Redis/InfoClient 映射，非生产或预览白名单域名依据请求参数 siteId 或 xhId 定位。 |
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
| `query` | `albumId` | `java.lang.Integer` | 是 | - |  |
| `query` | `page` | `java.lang.Integer` | 否 | `1` |  |
| `query` | `size` | `java.lang.Integer` | 否 | `10` |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `mappingShId` | `pcWeb.domainShId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：官网相册照片列表接口（GET /pcWeb/album/photos），公开白名单路径，跳过认证与主体校验，仅受全局 IP+URI 频控、请求签名校验与慢 SQL 日志约束，并由 @DomainMapping 注入官网租户 shId。albumId 必填：先按主键读 zp_album，再分页查询该相册已上线照片（zp_album_photo，deleted=0、online=true，按 sort_order 排序），并读相册发布时间公告，返回 count/total/list/album/publishTime。只读接口，无写库、无 Feign、无事务。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | albumMapper.selectByPrimaryKey(albumId) 按主键读取相册实体 | zp_album | 得到 album（本接口不校验其是否存在或上下架） | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumServiceImpl.java#L377` |
| 2 | 无条件（前置校验通过后执行） | PageHelper.startPage(page,limit) 开启分页，page/size 未传时取默认值 1/10 | 分页参数 page/size | 设置分页上下文 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumServiceImpl.java#L375-L395` |
| 3 | 无条件（前置校验通过后执行） | photoMapper.selectByExample(example) 查询 zp_album_photo：shId+albumId+deleted=0+online=true，order by sort_order | zp_album_photo | 返回该相册已上线照片分页列表 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumPhotoServiceImpl.java#L46` |
| 4 | 无条件（前置校验通过后执行） | albumMapper.selectPublishTime(shId) 查询该租户相册发布时间公告 | zp_album | 得到 publishTime 对象 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumServiceImpl.java#L385`, `xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/TkAlbumMapper.xml#L34-41` |
| 5 | 无条件（前置校验通过后执行） | 组装 count/total/list/album/publishTime；照片列表为 null 时整体返回 null | 响应体 count/total/list/album/publishTime | HTTP 200、业务码 0 返回相册照片分页数据 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumServiceImpl.java#L375-L395` |

### 5.3 边界条件与异常分支

- 请求命中 /pcWeb/album/photos（SecurityConfig 白名单路径） → 跳过认证与主体校验，仅受全局 IP+URI 频控、请求签名校验与慢 SQL 日志约束（`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`, `xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L45-L48`）
- 缺少必填参数 albumId → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- albumId/page/size 传非整数值 → 返回 HTTP 200、业务码 445（MethodArgumentTypeMismatchException）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- 域名映射上下文注入缺失（@DomainMapping 解析不到租户） → 返回 HTTP 200、业务码 426（NoAuthorityException）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- 照片查询结果 list 为 null → service 返回 null，controller 以 ResponseUtil.ok(null) 返回 HTTP 200、业务码 0（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumServiceImpl.java#L375-L395`）

### 5.4 静态不可判定 / 待核实项

- selectPublishTime 的 XML 查询逻辑（TkAlbumMapper.xml#L34-41）未展开具体过滤条件。
- 本接口未校验相册存在性或发布状态，album 为 null 时仍会返回。
- count 与 total 均取 PageInfo.of(list).getTotal()，两者语义完全相同。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_album` | 无条件 | `albumMapper.selectByPrimaryKey(albumId)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumServiceImpl.java#L377` |
| `read` (SELECT) | `zp_album` | 无条件 | `albumMapper.selectPublishTime(shId)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumServiceImpl.java#L385` / XML `xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/TkAlbumMapper.xml#L34-41` |
| `read` (SELECT) | `zp_album_photo` | 无条件 | `photoMapper.selectByExample(example)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumPhotoServiceImpl.java#L46` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.pcWeb.controller.PcAlbumController#photos(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/pcWeb/controller/PcAlbumController.java#L45-L50`
- `[L1 service]` `com.shy.db.service.impl.AlbumServiceImpl#getPcAlbumPhotoList(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumServiceImpl.java#L375-L395`
- `[L2 service]` `com.shy.db.service.impl.AlbumPhotoServiceImpl#selectListByAlbum(java.lang.Integer,java.lang.Integer,java.lang.Boolean)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumPhotoServiceImpl.java#L38-L47`
