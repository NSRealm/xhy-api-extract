# `POST /minaAdmin/infoApp/news_events/{id}/delete` — delete

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-info-service` (`xhy-info-service`, 端口 `8096`) |
| 路由 ID | `dce1edb8d9f1962b` |
| 声明路径模板 | `/minaAdmin/${application.prefix}/news_events/{id}/delete` |
| 解析后路径 | `/minaAdmin/infoApp/news_events/{id}/delete` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.info.controller.minaAdmin.MinaNewsEventsController#delete(java.lang.Integer,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-info-service/src/main/java/com/info/controller/minaAdmin/MinaNewsEventsController.java#L54-L62` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：8） |
| 路径占位符 | `${application.prefix}` → `infoApp` (local) |

> Javadoc: @return

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 80 | `paramInjection` | `param.request-sh-id` | 服务端从登录令牌主体向标注 @RequestShId 的 Integer 形参注入当前租户 shId，彻底忽略前端传入的 shId 参数；默认 required=true，无租户归属（未登录或平台身份 shId<=0/null）直接返回 426 拒绝。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 155 | `tenant` | `tenant.info-set-sharding` | xhy-info-service 通过 ShardingSphere 对逻辑表 xhy_info_set 按 sh_id 做物理分表（租户 500 独占 xhy_info_set_500，其余租户共用 xhy_info_set_0），不提供自动行级租户隔离。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `path` | `id` | `java.lang.Integer` | 是 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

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
      "const": "删除成功条数"
    },
    "data": {
      "type": "integer"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：小程序管理端删除新闻/风采文章接口。在事务内更新删除 xhy_article，并级联清理 xhy_article_category、xhy_home_slide 与 xhy_home_headline 的关联记录，最后删除对应租户的 Redis 缓存。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 请求通过认证、签名与管理端主体校验 | 接收管理端 POST 请求，解析路径参数 id 与 @RequestShId Integer shId，调用带 @Transactional(rollbackFor = Exception.class) 注解的 articleService.delete(shId, id) | ArticleServiceImpl#delete | 开启事务并进入文章删除逻辑 | `xhy-info-service/src/main/java/com/info/controller/minaAdmin/MinaNewsEventsController.java#L58-L60`, `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L405-L407` |
| 2 | 无分支条件，必经执行 | 调用 articleDao.deleteWithEs(articleId, shId)，底层执行 articleMapper.deleteWithEs(articleId, shId) 操作 xhy_article，且 XhyArticleDaoImpl 固定返回 1 | xhy_article | 操作 xhy_article 并返回 result=1（若 result == 0 则提前返回 0，但因固定返回 1 不会触发该提前返回） | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L409`, `xhy-info-service/src/main/java/com/info/dao/impl/XhyArticleDaoImpl.java#L35-L37` |
| 3 | result != 0 | 调用 articleCategoryDao.deleteByArticleId(articleId)，按 articleId 与 deleted=0 条件调用 this.remove(wrapper) 删除 xhy_article_category 记录 | xhy_article_category | 清理 xhy_article_category 中的文章栏目关联记录 | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L414`, `xhy-info-service/src/main/java/com/info/dao/impl/XhyArticleCategoryDaoImpl.java#L27-L30` |
| 4 | result != 0 | 调用 homeSlideDao.deleteByArticleId(articleId)，按 articleId 与 deleted=0 条件调用 this.remove(wrapper) 删除 xhy_home_slide 记录 | xhy_home_slide | 清理 xhy_home_slide 中关联该文章的轮播记录 | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L416`, `xhy-info-service/src/main/java/com/info/dao/impl/XhyHomeSlideDaoImpl.java#L27-L30` |
| 5 | result != 0 | 调用 homeHeadlineDao.deleteByLinkId(articleId.toString(), 2, shId)，按 linkId、type=2、shId 条件调用 this.remove(wrapper) 删除 xhy_home_headline 记录 | xhy_home_headline | 清理 xhy_home_headline 中关联该文章的头条记录 | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L417`, `xhy-info-service/src/main/java/com/info/dao/impl/XhyHomeHeadlineDaoImpl.java#L24-L27` |
| 6 | result != 0 | 调用 redisUtil.batchDel(Constants.PC_ARTICLE_IDS + shId) 扫描并批量删除匹配缓存，再调用 redisUtil.del(Constants.WX_HOME_NEWS + shId) 删除微信首页新闻缓存 | RedisUtil#batchDel, RedisUtil#del | 删除对应租户的 Redis 缓存并解绑连接 | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L419-L420`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L90-L103`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L109-L129` |
| 7 | 事务内各步骤执行未抛出异常 | 服务返回 result，Controller 返回 ResponseUtil.ok("删除成功条数", num) | ResponseUtil#ok | 返回 HTTP 200、businessCode 0 的 JSON 响应 | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L421`, `xhy-info-service/src/main/java/com/info/controller/minaAdmin/MinaNewsEventsController.java#L60-L61` |

### 5.2 副作用汇总

- **database_write** `xhy_article`：调用 articleMapper.deleteWithEs(articleId, shId) 对 xhy_article 执行按 articleId 与 shId 条件的更新删除操作（`xhy-info-service/src/main/java/com/info/dao/impl/XhyArticleDaoImpl.java#L35-L37`）
- **database_write** `xhy_article_category`：调用 this.remove(wrapper) 删除 xhy_article_category 中 articleId 匹配且 deleted=0 的关联记录（`xhy-info-service/src/main/java/com/info/dao/impl/XhyArticleCategoryDaoImpl.java#L27-L30`）
- **database_write** `xhy_home_slide`：调用 this.remove(wrapper) 删除 xhy_home_slide 中 articleId 匹配且 deleted=0 的轮播关联记录（`xhy-info-service/src/main/java/com/info/dao/impl/XhyHomeSlideDaoImpl.java#L27-L30`）
- **database_write** `xhy_home_headline`：调用 this.remove(wrapper) 删除 xhy_home_headline 中 linkId=articleId.toString()、type=2 且 shId 匹配的头条记录（`xhy-info-service/src/main/java/com/info/dao/impl/XhyHomeHeadlineDaoImpl.java#L24-L27`）
- **cache_delete** `Redis (Constants.PC_ARTICLE_IDS + shId*, Constants.WX_HOME_NEWS + shId)`：调用 redisUtil.batchDel(Constants.PC_ARTICLE_IDS + shId) 与 redisUtil.del(Constants.WX_HOME_NEWS + shId) 清理对应租户的 Redis 缓存（`xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L419-L420`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L93-L95`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L112-L126`）

### 5.3 边界条件与异常分支

- result == 0 提前返回分支与 DAO 返回值差异：ArticleServiceImpl 判断 if (result == 0) return 0 以防止跨租户级联误删，但 XhyArticleDaoImpl.deleteWithEs 调用 articleMapper.deleteWithEs 后未取其返回值而固定返回 1 → 正常执行下 result 恒为 1，不会触发提前返回 0；即使文章不属于当前 shId，仍会继续删除 xhy_article_category 与 xhy_home_slide 中按 articleId 匹配的记录（`xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L409-L413`, `xhy-info-service/src/main/java/com/info/dao/impl/XhyArticleDaoImpl.java#L35-L37`）
- 上下文缺少 @RequestShId 租户身份注入 → 抛出 NoAuthorityException，返回 HTTP 200、businessCode 426（`xhy-info-service/src/main/java/com/info/controller/minaAdmin/MinaNewsEventsController.java#L59`）
- 路径参数 id 缺失或类型转换失败 → 分别触发 MissingServletRequestParameterException（businessCode 443）或 MethodArgumentTypeMismatchException（businessCode 445）（`xhy-info-service/src/main/java/com/info/controller/minaAdmin/MinaNewsEventsController.java#L59`）

### 5.4 静态不可判定 / 待核实项

- XhyArticleMapper.xml 中 deleteWithEs 的具体 SQL 语句体未在 sourceSlices 中展开（静态事实 dbOps 确认其为 UPDATE xhy_article）。
- xhy_article_category、xhy_home_slide、xhy_home_headline 执行 this.remove(wrapper) 时是物理 DELETE 还是 MyBatis-Plus 逻辑删除取决于各实体注解与全局配置，当前切片未展开。
- Constants.PC_ARTICLE_IDS 与 Constants.WX_HOME_NEWS 的具体字符串前缀值未在当前切片中展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (UPDATE) | `xhy_article` | 无条件 | `articleMapper.deleteWithEs(articleId,shId)` | `xhy-info-service/src/main/java/com/info/dao/impl/XhyArticleDaoImpl.java#L36` / XML `xhy-info-service/src/main/java/com/info/mapper/xml/XhyArticleMapper.xml#L34-37` |
| `write` (DML) | `xhy_article_category` | 无条件 | `this.remove(wrapper)` | `xhy-info-service/src/main/java/com/info/dao/impl/XhyArticleCategoryDaoImpl.java#L30` |
| `write` (DML) | `xhy_home_slide` | 无条件 | `this.remove(wrapper)` | `xhy-info-service/src/main/java/com/info/dao/impl/XhyHomeSlideDaoImpl.java#L30` |
| `write` (DML) | `xhy_home_headline` | 无条件 | `this.remove(wrapper)` | `xhy-info-service/src/main/java/com/info/dao/impl/XhyHomeHeadlineDaoImpl.java#L27` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L405`)
- **事件 / Redis / MQ 交互**：`batchDel` (`xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L419`); `del` (`xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L420`); `execute` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L112`); `scan` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L117`); `delete` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L125`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L128`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L128`); `delete` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L95`); `delete` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L97`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L101`)

**调用链源码切片索引**：

- `[L0 controller]` `com.info.controller.minaAdmin.MinaNewsEventsController#delete(java.lang.Integer,java.lang.Integer)` → `xhy-info-service/src/main/java/com/info/controller/minaAdmin/MinaNewsEventsController.java#L54-L62`
- `[L1 service]` `com.info.service.impl.ArticleServiceImpl#delete(java.lang.Integer,java.lang.Integer)` → `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L405-L422`
- `[L2 service]` `com.info.dao.impl.XhyArticleDaoImpl#deleteWithEs(java.lang.Integer,java.lang.Integer)` → `xhy-info-service/src/main/java/com/info/dao/impl/XhyArticleDaoImpl.java#L34-L38`
- `[L2 service]` `com.info.dao.impl.XhyArticleCategoryDaoImpl#deleteByArticleId(java.lang.Integer)` → `xhy-info-service/src/main/java/com/info/dao/impl/XhyArticleCategoryDaoImpl.java#L26-L31`
- `[L2 service]` `com.info.dao.impl.XhyHomeSlideDaoImpl#deleteByArticleId(java.lang.Integer)` → `xhy-info-service/src/main/java/com/info/dao/impl/XhyHomeSlideDaoImpl.java#L26-L31`
- `[L2 service]` `com.info.dao.impl.XhyHomeHeadlineDaoImpl#deleteByLinkId(java.lang.String,int,java.lang.Integer)` → `xhy-info-service/src/main/java/com/info/dao/impl/XhyHomeHeadlineDaoImpl.java#L23-L28`
- `[L2 other]` `com.shy.common.util.RedisUtil#batchDel(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L106-L130`
- `[L2 other]` `com.shy.common.util.RedisUtil#del(java.lang.String[])` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L84-L104`
