# `POST /admin/infoApp/article/updateCategorySn` — updateCategorySn

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-info-service` (`xhy-info-service`, 端口 `8096`) |
| 路由 ID | `b8e0c5869dab9aec` |
| 声明路径模板 | `/admin/${application.prefix}/article/updateCategorySn` |
| 解析后路径 | `/admin/infoApp/article/updateCategorySn` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.info.controller.admin.AdminArticleController#updateCategorySn(java.lang.Integer,java.util.List,java.util.List)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-info-service/src/main/java/com/info/controller/admin/AdminArticleController.java#L196-L200` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：6） |
| 路径占位符 | `${application.prefix}` → `infoApp` (local) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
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
| `queryOrForm` | `articleIds` | `java.util.List<java.lang.Integer>` | 是 | - |  |
| `queryOrForm` | `categoryIds` | `java.util.List<java.lang.Integer>` | 否 | `` |  |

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
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（1 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端批量更新文章所属栏目接口（POST /admin/infoApp/article/updateCategorySn）。在事务内校验目标栏目合法性后，清空指定文章的旧 xhy_article_category 关联并批量写入新关联，随后清理 PC 文章列表缓存。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 请求进入 POST /admin/infoApp/article/updateCategorySn | 控制器接收上下文 @RequestShId shId、必填列表 articleIds 及可选列表 categoryIds（默认 ""），调用 articleService.updateCategorySn(shId, articleIds, categoryIds) | AdminArticleController#updateCategorySn, ArticleServiceImpl#updateCategorySn | 进入 @Transactional(rollbackFor = Exception.class) 事务方法 | `xhy-info-service/src/main/java/com/info/controller/admin/AdminArticleController.java#L196-L198` |
| 2 | CollUtil.isNotEmpty(categoryIds) | 调用 categoryDao.checkCategory(categoryIds)：若 categoryIds 非空，经 findByIds -> listByIds 查询 xhy_category 表并校验是否存在 isList == 2 的栏目 | xhy_category | 若存在 isList == 2 的栏目则抛出 ValidateException("文章栏目不合法！")（业务码 447）并回滚；若 categoryIds 为空则跳过校验 | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L513`, `xhy-info-service/src/main/java/com/info/dao/impl/XhyCategoryDaoImpl.java#L49-L55`, `xhy-info-service/src/main/java/com/info/entity/common/XhyBaseDaoImpl.java#L58-L60` |
| 3 | 栏目校验通过后执行 | 调用 articleCategoryDao.deleteArticleCategoryByArticleIds(shId, articleIds) 构造 shId、articleId in articleIds、deleted = 0 条件并执行 this.remove(wrapper) 删除原关联 | xhy_article_category | 移除目标文章在当前租户下的旧 xhy_article_category 关联 | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L515`, `xhy-info-service/src/main/java/com/info/dao/impl/XhyArticleCategoryDaoImpl.java#L38-L43` |
| 4 | !articleCategoryList.isEmpty() | 通过 genArticleCategoryList(shId, articleIds, categoryIds) 生成关联列表，并在非空时调用 articleCategoryDao.batchInsert(articleCategoryList) 批量写入 xhy_article_category 表 | xhy_article_category | 写入新的文章栏目关联记录（若 categoryIds 为空且生成列表为空则仅清空旧关联） | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L516-L519` |
| 5 | 数据库操作完成后执行 | 调用 redisUtil.batchDel(Constants.PC_ARTICLE_IDS + shId) 扫描并删除匹配的 Redis 键，最后控制器返回 ResponseUtil.ok() | RedisUtil#batchDel | 清理缓存并返回 HTTP 200、业务码 0 | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L520`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L112-L126`, `xhy-info-service/src/main/java/com/info/controller/admin/AdminArticleController.java#L199` |

### 5.2 副作用汇总

- **DB_WRITE** `xhy_article_category`：先按 shId、articleId in articleIds、deleted = 0 条件删除原有文章栏目映射，再在生成的 articleCategoryList 非空时批量插入新关联记录（`xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L515-L519`, `xhy-info-service/src/main/java/com/info/dao/impl/XhyArticleCategoryDaoImpl.java#L39-L42`）
- **CACHE_DELETE** `Redis (Constants.PC_ARTICLE_IDS + shId*)`：扫描匹配 Constants.PC_ARTICLE_IDS + shId + "*" 的 Redis 键，若非空则批量删除（`xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L520`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L109-L129`）

### 5.3 边界条件与异常分支

- 缺少必填参数 articleIds → 触发 MissingServletRequestParameterException，由 GlobeExceptionHandler 返回 HTTP 200、业务码 443（`xhy-info-service/src/main/java/com/info/controller/admin/AdminArticleController.java#L197`）
- 参数类型转换或绑定失败 → 触发 MethodArgumentTypeMismatchException，由 GlobeExceptionHandler 返回 HTTP 200、业务码 445（`xhy-info-service/src/main/java/com/info/controller/admin/AdminArticleController.java#L197`）
- 上下文租户 @RequestShId 注入缺失 → 抛出 NoAuthorityException，由 GlobeExceptionHandler 返回 HTTP 200、业务码 426（`xhy-info-service/src/main/java/com/info/controller/admin/AdminArticleController.java#L197`）
- categoryIds 非空且所查栏目中存在 getIsList() == 2 的记录 → 抛出 ValidateException("文章栏目不合法！")，返回 HTTP 200、业务码 447，且事务回滚（`xhy-info-service/src/main/java/com/info/dao/impl/XhyCategoryDaoImpl.java#L50-L54`）

### 5.4 静态不可判定 / 待核实项

- this.remove(wrapper) 触发的是物理删除还是逻辑删除取决于 XhyArticleCategory 实体的 @TableLogic 注解配置，源码切片未包含实体定义。
- XhyArticleCategoryBo#genArticleCategoryList 与 articleCategoryDao.batchInsert 的具体实现及 SQL 未在切片中展开。
- 入参 articleIds 是否全部归属于当前 shId 在本方法中未显式校验（仅在删除条件中限定了 shId）。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `xhy_article_category` | L517 if (!articleCategoryList.isEmpty()) | `articleCategoryDao.batchInsert(articleCategoryList)` | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L518` |
| `write` (DML) | `xhy_article_category` | 无条件 | `this.remove(wrapper)` | `xhy-info-service/src/main/java/com/info/dao/impl/XhyArticleCategoryDaoImpl.java#L42` |
| `read` (SELECT) | `xhy_category` | L50 if (CollUtil.isNotEmpty(categoryIds)) | `listByIds(idList)` | `xhy-info-service/src/main/java/com/info/entity/common/XhyBaseDaoImpl.java#L59` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L50 if (CollUtil.isNotEmpty(categoryIds)) | `new ValidateException("文章栏目不合法！")` | `xhy-info-service/src/main/java/com/info/dao/impl/XhyCategoryDaoImpl.java#L53` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L511`)
- **事件 / Redis / MQ 交互**：`batchDel` (`xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L520`); `execute` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L112`); `scan` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L117`); `delete` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L125`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L128`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L128`)

**调用链源码切片索引**：

- `[L0 controller]` `com.info.controller.admin.AdminArticleController#updateCategorySn(java.lang.Integer,java.util.List,java.util.List)` → `xhy-info-service/src/main/java/com/info/controller/admin/AdminArticleController.java#L196-L200`
- `[L1 service]` `com.info.service.impl.ArticleServiceImpl#updateCategorySn(java.lang.Integer,java.util.List,java.util.List)` → `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L510-L521`
- `[L2 service]` `com.info.dao.impl.XhyCategoryDaoImpl#checkCategory(java.util.List)` → `xhy-info-service/src/main/java/com/info/dao/impl/XhyCategoryDaoImpl.java#L48-L56`
- `[L2 service]` `com.info.dao.impl.XhyArticleCategoryDaoImpl#deleteArticleCategoryByArticleIds(java.lang.Integer,java.util.List)` → `xhy-info-service/src/main/java/com/info/dao/impl/XhyArticleCategoryDaoImpl.java#L38-L43`
- `[L2 other]` `com.shy.common.util.RedisUtil#batchDel(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L106-L130`
- `[L3 dao]` `com.info.entity.common.XhyBaseDaoImpl#findByIds(java.util.Collection)` → `xhy-info-service/src/main/java/com/info/entity/common/XhyBaseDaoImpl.java#L57-L61`（条件：`L50 if (CollUtil.isNotEmpty(categoryIds))`）
