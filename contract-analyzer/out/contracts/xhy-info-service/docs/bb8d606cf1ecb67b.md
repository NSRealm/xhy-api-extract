# `POST /admin/infoApp/article/updateOuterLink` — updateOuterLink

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-info-service` (`xhy-info-service`, 端口 `8096`) |
| 路由 ID | `bb8d606cf1ecb67b` |
| 声明路径模板 | `/admin/${application.prefix}/article/updateOuterLink` |
| 解析后路径 | `/admin/infoApp/article/updateOuterLink` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.info.controller.admin.AdminArticleController#updateOuterLink(java.lang.Integer,java.lang.Integer,java.lang.String)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-info-service/src/main/java/com/info/controller/admin/AdminArticleController.java#L186-L193` |
| 行为复杂度 | `BRANCHED`（调用闭包方法数：4） |
| 路径占位符 | `${application.prefix}` → `infoApp` (local) |

> Javadoc: 修改文章外链

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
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
| `queryOrForm` | `id` | `java.lang.Integer` | 否 | - |  |
| `queryOrForm` | `remoteUrl` | `java.lang.String` | 否 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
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
      "const": "更新成功条数"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端修改文章外链接口（POST /admin/infoApp/article/updateOuterLink）。校验文章存在且属于当前租户 shId 后，根据 remoteUrl 是否非空白分别更新或置空 xhy_article 表的外链与资源类型字段。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 请求进入 POST /admin/infoApp/article/updateOuterLink | 控制器接收 @RequestShId shId 及可选参数 id、remoteUrl，调用 articleService.updateOuterLink(shId, id, remoteUrl) | AdminArticleController#updateOuterLink, ArticleServiceImpl#updateOuterLink | 进入修改文章外链服务方法 | `xhy-info-service/src/main/java/com/info/controller/admin/AdminArticleController.java#L189-L191` |
| 2 | 无条件执行 | 调用 articleDao.findById(id) 查询 xhy_article 表文章记录 | xhy_article | 获取 XhyArticleBo 对象（或 null） | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L577` |
| 3 | article == null \|\| !Objects.equals(article.getShId(), shId) | 通过 AssertUtils.error 校验文章存在性及当前租户 shId 归属 | AssertUtils.error | 抛出 ValidateException("文章不存在或无操作权限")，返回业务码 447 | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L579-L580` |
| 4 | 分支一：str != null && str.trim().length() > 0；分支二：remoteUrl 为 null 或纯空白串 | 调用 CommonUtil.isNotBlank(remoteUrl) 判断 remoteUrl 是否非空白，分两路更新 xhy_article 表：非空白时调用 XhyArticleBo.getResourceType(remoteUrl) 并执行 articleDao.updateArticleOuterLink(shId, id, resourceType, remoteUrl)；否则执行 articleDao.updateArticleOuterLinkToNull(shId, id) | xhy_article | 更新 xhy_article 表外链字段并返回更新条数 num | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L581-L586`, `xhy-common/src/main/java/com/shy/common/util/CommonUtil.java#L394-L395`, `xhy-info-service/src/main/java/com/info/dao/impl/XhyArticleDaoImpl.java#L115-L123`, `xhy-info-service/src/main/java/com/info/mapper/xml/XhyArticleMapper.xml#L13-L18`, `xhy-info-service/src/main/java/com/info/mapper/xml/XhyArticleMapper.xml#L19-L24` |
| 5 | 数据库更新完成后执行 | 控制器将 num 封装为 ResponseUtil.ok("更新成功条数", num) 返回给调用方 | ResponseUtil.ok | 返回 HTTP 200、业务码 0 及更新条数 | `xhy-info-service/src/main/java/com/info/controller/admin/AdminArticleController.java#L191-L192` |

### 5.2 副作用汇总

- **DB_WRITE** `xhy_article`：当 remoteUrl 非空白时调用 updateArticleOuterLink 更新 xhy_article 表的外链地址与资源类型；当 remoteUrl 为 null 或空白串时调用 updateArticleOuterLinkToNull 置空 xhy_article 表的外链相关字段（`xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L581-L586`, `xhy-info-service/src/main/java/com/info/dao/impl/XhyArticleDaoImpl.java#L115-L123`, `xhy-info-service/src/main/java/com/info/mapper/xml/XhyArticleMapper.xml#L13-L18`, `xhy-info-service/src/main/java/com/info/mapper/xml/XhyArticleMapper.xml#L19-L24`）

### 5.3 边界条件与异常分支

- 参数类型转换或绑定失败 → 触发 MethodArgumentTypeMismatchException，由 GlobeExceptionHandler 返回 HTTP 200、业务码 445（`xhy-info-service/src/main/java/com/info/controller/admin/AdminArticleController.java#L190`）
- 上下文租户 @RequestShId 注入缺失 → 抛出 NoAuthorityException，由 GlobeExceptionHandler 返回 HTTP 200、业务码 426（`xhy-info-service/src/main/java/com/info/controller/admin/AdminArticleController.java#L190`）
- article == null || !Objects.equals(article.getShId(), shId) → 通过 AssertUtils.error 抛出 ValidateException("文章不存在或无操作权限")，返回 HTTP 200、业务码 447（`xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L579-L580`）

### 5.4 静态不可判定 / 待核实项

- XhyArticleBo.getResourceType(remoteUrl) 的资源类型判定逻辑未在切片中展开。
- XhyArticleMapper.xml#L13-L18 与 #L19-L24 的具体 SQL 更新列未在切片中展开。
- 本方法未见 Redis 缓存删除调用，前端/列表缓存一致性策略静态无法判定。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_article` | 无条件 | `articleDao.findById(id)` | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L577` |
| `write` (UPDATE) | `xhy_article` | L581 if (CommonUtil.isNotBlank(remoteUrl)) | `articleMapper.updateArticleOuterLink(shId,id,resourceType,remoteUrl)` | `xhy-info-service/src/main/java/com/info/dao/impl/XhyArticleDaoImpl.java#L117` / XML `xhy-info-service/src/main/java/com/info/mapper/xml/XhyArticleMapper.xml#L13-18` |
| `write` (UPDATE) | `xhy_article` | L581 else !(CommonUtil.isNotBlank(remoteUrl)) | `articleMapper.updateArticleOuterLinkToNull(shId,id)` | `xhy-info-service/src/main/java/com/info/dao/impl/XhyArticleDaoImpl.java#L122` / XML `xhy-info-service/src/main/java/com/info/mapper/xml/XhyArticleMapper.xml#L19-24` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(article == null \|\| !Objects.equals(article.getShId(),shId),"文章不存在或无操作权限")` | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L579` |


**调用链源码切片索引**：

- `[L0 controller]` `com.info.controller.admin.AdminArticleController#updateOuterLink(java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-info-service/src/main/java/com/info/controller/admin/AdminArticleController.java#L186-L193`
- `[L1 service]` `com.info.service.impl.ArticleServiceImpl#updateOuterLink(java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L575-L587`
- `[L2 service]` `com.info.dao.impl.XhyArticleDaoImpl#updateArticleOuterLink(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-info-service/src/main/java/com/info/dao/impl/XhyArticleDaoImpl.java#L115-L118`（条件：`L581 if (CommonUtil.isNotBlank(remoteUrl))`）
- `[L2 service]` `com.info.dao.impl.XhyArticleDaoImpl#updateArticleOuterLinkToNull(java.lang.Integer,java.lang.Integer)` → `xhy-info-service/src/main/java/com/info/dao/impl/XhyArticleDaoImpl.java#L120-L123`（条件：`L581 else !(CommonUtil.isNotBlank(remoteUrl))`）
