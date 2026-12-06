# `GET /server/interactive/getStatisticsByArticleId` — getStatisticsByArticleId

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `8faffc1b0da2dfd5` |
| 声明路径模板 | `/server/interactive/getStatisticsByArticleId` |
| 解析后路径 | `/server/interactive/getStatisticsByArticleId` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.shy.server.interactiveServer#getStatisticsByArticleId(java.lang.Integer,java.lang.Long,java.lang.String,java.lang.Long,java.lang.Integer)` |
| 声明返回类型 | `java.util.Map<java.lang.String,java.lang.Object>` |
| 源码位置 | `xhy-api/src/main/java/com/shy/server/interactiveServer.java#L41-L45` |
| 行为复杂度 | `BRANCHED`（调用闭包方法数：5） |
| 内部 Feign 调用方 | `ApiClient.getStatisticsByArticleId(java.lang.Integer,java.lang.Long,java.lang.String,java.lang.Long,java.lang.Integer)` |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 1 | `authentication` | `auth.ignore-path` | 命中白名单的请求不进入 Spring Security 过滤链，不需要 Authorization，也不做管理端主体类型校验；即使带了令牌也不会被解析到 SecurityContext。 |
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
| `query` | `articleId` | `java.lang.Long` | 是 | - |  |
| `query` | `openId` | `java.lang.String` | 是 | - |  |
| `query` | `userId` | `java.lang.Long` | 否 | - |  |
| `query` | `type` | `java.lang.Integer` | 是 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `-` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": "object",
  "additionalProperties": true
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：GET /server/interactive/getStatisticsByArticleId 为公开统计接口（安全链白名单 /**/server/**，跳过认证），必填 shId、articleId、openId、type，userId 可选。先 getArticleInteractiveData 读取 zp_article_interactive 汇总并封装 collects/likes/likeDisplay/views/viewDisplay/forwards；再按 userId 为空或 <=0 时用 openId、否则用 userId 查本人互动记录 myInteractive；type 为 2 或 6 时额外用 getCountBySubjectId 统计 zp_comment 评论数，最终返回 Map。全程只读。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 绑定并校验必填 query 参数 shId、articleId、openId、type（userId 可选），调用 articleInteractiveService.getStatisticsByArticleId(shId, articleId, openId, type, userId) | GET /server/interactive/getStatisticsByArticleId, com.shy.server.interactiveServer#getStatisticsByArticleId | 进入只读统计逻辑；缺参或类型错误由全局异常处理器转 443/445 | `xhy-api/src/main/java/com/shy/server/interactiveServer.java#L41-L45` |
| 2 | 无条件（前置校验通过后执行） | 调用 articleInteractiveMapper.getArticleInteractiveData(shId, articleId, type) 读取 zp_article_interactive 汇总，并把 collects/likes/likeDisplay/views/viewDisplay/forwards 放入返回 Map | zp_article_interactive | Map 装入 6 个统计字段 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L55-L63`, `xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/ZpArticleInteractiveMapper.xml#L37-50` |
| 3 | 仅在 L65 if (userId == null \|\| userId == 0) 成立时触发 | openId 非空时调用 getInteractiveByOpenId → articleInteractiveMapper.selectByExampleLimitOne(example)（shId/articleId/type/openId/deleted=0）；openId 为空则 myInteractive=null，结果放入 map 的 myInteractive | zp_article_interactive | 得到 openId 维度本人互动记录或 null | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L65-L70`, `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L80-L84` |
| 4 | 仅在 L65 else !(userId == null \|\| userId == 0) 成立时触发 | 调用 getInteractiveByUserId → articleInteractiveMapper.selectByExampleLimitOne(example)（shId/articleId/type/userId/deleted=0），结果放入 map 的 myInteractive | zp_article_interactive | 得到 userId 维度本人互动记录或 null | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L67-L70`, `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L145-L150` |
| 5 | 仅在 L72 if (type == 2 \|\| type == 6) 成立时触发 | 调用 commentService.getCountBySubjectId(articleId, type==2 ? 3 : 6) → commentMapper.selectCountByExample(example) 统计 zp_comment（subjectId/type/deleted=0/onShow=1），结果放入 commentCount | zp_comment | 返回 Map 增加 commentCount 评论数 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L72-L74`, `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CommentServiceImpl.java#L173-L178` |
| 6 | 无条件（前置校验通过后执行） | 返回 Map<String,Object>（六个统计字段、myInteractive，type 为 2/6 时含 commentCount） | java.util.Map | HTTP 200 返回统计 Map JSON | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L77-L78`, `xhy-api/src/main/java/com/shy/server/interactiveServer.java#L44` |

### 5.3 边界条件与异常分支

- 缺少必填 query 参数 shId、articleId、openId 或 type → 返回 HTTP 200、业务码 443（参数不对）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- 参数类型转换失败（shId/articleId/type 非整数或 userId 非 long） → 返回 HTTP 200、业务码 445（参数值不对）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- userId 未传或为 0 且 openId 为空 → myInteractive 取 null，响应中该字段为 null（HTTP 200）（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L65-L70`）
- type 不为 2 且不为 6 → 不查询评论数，响应 Map 中不含 commentCount 键（HTTP 200）（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L72-L75`）

### 5.4 静态不可判定 / 待核实项

- getArticleInteractiveData 无记录时是否返回 null 未静态判定；若为 null，L58 起解引用会抛 NPE。
- getCountBySubjectId 的 type 映射（2→3、6→6）的业务含义未在切片中说明。
- openId 传空串时是否等同 null 未在服务层显式判断。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_article_interactive` | 无条件 | `articleInteractiveMapper.getArticleInteractiveData(shId,articleId,type)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L55` / XML `xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/ZpArticleInteractiveMapper.xml#L37-50` |
| `read` (SELECT) | `zp_article_interactive` | L65 if (userId == null \|\| userId == 0) | `articleInteractiveMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L84` |
| `read` (SELECT) | `zp_article_interactive` | L65 else !(userId == null \|\| userId == 0) | `articleInteractiveMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L150` |
| `read` (SELECT) | `zp_comment` | L72 if (type == 2 \|\| type == 6) | `commentMapper.selectCountByExample(example)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CommentServiceImpl.java#L178` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.server.interactiveServer#getStatisticsByArticleId(java.lang.Integer,java.lang.Long,java.lang.String,java.lang.Long,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/server/interactiveServer.java#L41-L45`
- `[L1 service]` `com.shy.db.service.impl.ArticleInteractiveServiceImpl#getStatisticsByArticleId(java.lang.Integer,java.lang.Long,java.lang.String,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L53-L78`
- `[L2 service]` `com.shy.db.service.impl.ArticleInteractiveServiceImpl#getInteractiveByOpenId(java.lang.Integer,java.lang.Long,java.lang.String,java.lang.Integer)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L80-L85`（条件：`L65 if (userId == null || userId == 0)`）
- `[L2 service]` `com.shy.db.service.impl.ArticleInteractiveServiceImpl#getInteractiveByUserId(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L145-L151`（条件：`L65 else !(userId == null || userId == 0)`）
- `[L2 service]` `com.shy.db.service.impl.CommentServiceImpl#getCountBySubjectId(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CommentServiceImpl.java#L173-L179`（条件：`L72 if (type == 2 || type == 6)`）
