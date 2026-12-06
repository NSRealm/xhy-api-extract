# `POST /info/server/updateArticleEsSyncStatus` — updateArticleEsSyncStatus

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-info-service` (`xhy-info-service`, 端口 `8096`) |
| 路由 ID | `bc2ad8d04d75dbf1` |
| 声明路径模板 | `/info/server/updateArticleEsSyncStatus` |
| 解析后路径 | `/info/server/updateArticleEsSyncStatus` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.info.server.InfoServer#updateArticleEsSyncStatus(java.util.List)` |
| 声明返回类型 | `java.lang.Boolean` |
| 源码位置 | `xhy-info-service/src/main/java/com/info/server/InfoServer.java#L53-L56` |
| 行为复杂度 | `SIMPLE_CRUD`（调用闭包方法数：2） |
| 内部 Feign 调用方 | `InfoClient.updateArticleEsSyncStatus(java.util.List)` |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 1 | `authentication` | `auth.ignore-path` | 命中白名单的请求不进入 Spring Security 过滤链，不需要 Authorization，也不做管理端主体类型校验；即使带了令牌也不会被解析到 SecurityContext。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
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
| `body` | `articleIds` | `java.util.List<java.lang.Integer>` | 是 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `-` | `application/json` | `json` |  |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": [
    "boolean",
    "null"
  ]
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：内部白名单接口 POST /info/server/updateArticleEsSyncStatus，当传入的 articleIds 非空时批量将 xhy_article 表对应记录的 syncEs 字段更新为 true，为空时直接返回 true。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 命中安全链白名单 /**/server/**（跳过认证与主体校验） | 接收 POST /info/server/updateArticleEsSyncStatus 请求体 @RequestBody List<Integer> articleIds，委托调用 articleService.updateArticleEsSyncStatus(articleIds) | com.info.service.impl.ArticleServiceImpl#updateArticleEsSyncStatus | 进入 ArticleServiceImpl#updateArticleEsSyncStatus 执行业务逻辑 | `xhy-info-service/src/main/java/com/info/server/InfoServer.java#L53-L56` |
| 2 | 当 CollUtil.isEmpty(articleIds) 为真时直接返回 true | 检查 articleIds 是否为空集合 | articleIds | 跳过写库并 HTTP 200 返回 Boolean 值 true | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L1431-L1433` |
| 3 | 当 articleIds 非空时执行 | 构造 LambdaQueryWrapper<XhyArticle>（条件：id IN articleIds），设置 XhyArticle.syncEs = true 并调用 articleDao.update(article, wrapper) 更新 xhy_article 表 | xhy_article | 更新 xhy_article 表中对应文章的 syncEs 状态并 HTTP 200 返回 Boolean 更新结果 | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L1434-L1438`, `xhy-info-service/src/main/java/com/info/server/InfoServer.java#L55` |

### 5.2 副作用汇总

- **db_write** `xhy_article`：当 articleIds 非空时，调用 articleDao.update(article, wrapper) 将 xhy_article 表中 id 在 articleIds 内的记录 syncEs 字段更新为 true（`xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L1434-L1438`）

### 5.3 边界条件与异常分支

- 入参 articleIds 为 null 或空列表（CollUtil.isEmpty(articleIds)） → 不执行数据库更新操作，直接返回 true（`xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L1431-L1433`）

### 5.4 静态不可判定 / 待核实项

- 未在切片中展开 XhyArticle 实体字段与数据库列名（如 syncEs -> sync_es）的精确映射注解以及是否有 MyBatis-Plus 自动填充字段。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `xhy_article` | 无条件 | `articleDao.update(article,wrapper)` | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L1438` |


**调用链源码切片索引**：

- `[L0 controller]` `com.info.server.InfoServer#updateArticleEsSyncStatus(java.util.List)` → `xhy-info-service/src/main/java/com/info/server/InfoServer.java#L53-L56`
- `[L1 service]` `com.info.service.impl.ArticleServiceImpl#updateArticleEsSyncStatus(java.util.List)` → `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L1429-L1439`
