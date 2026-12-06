# `POST /admin/infoApp/article/clearArticlesImg` — clearArticlesImg

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-info-service` (`xhy-info-service`, 端口 `8096`) |
| 路由 ID | `c5c2bb81bb8cd8e0` |
| 声明路径模板 | `/admin/${application.prefix}/article/clearArticlesImg` |
| 解析后路径 | `/admin/infoApp/article/clearArticlesImg` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.info.controller.admin.AdminArticleController#clearArticlesImg(java.lang.Integer,java.lang.Integer[],java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-info-service/src/main/java/com/info/controller/admin/AdminArticleController.java#L270-L288` |
| 行为复杂度 | `SIMPLE_CRUD`（调用闭包方法数：3） |
| 路径占位符 | `${application.prefix}` → `infoApp` (local) |

> Javadoc: 仅限dep环境开放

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
| `queryOrForm` | `articleIds` | `java.lang.Integer[]` | 是 | - |  |
| `queryOrForm` | `delCos` | `java.lang.Integer` | 否 | `0` |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：仅限非生产环境使用的批量清理文章配图接口：若为生产环境直接空操作返回成功；否则调用 clearArticlesImg 更新 xhy_article 清除配图并返回受影响数量（delCos 参数未实际生效，cosCount 恒为 0）。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 请求到达控制器 | 判断 Constants.isProd() 是否为生产环境 | Constants#isProd, AdminArticleController#clearArticlesImg | 生产环境直接返回 ResponseUtil.ok()（业务码 0）并结束 | `xhy-info-service/src/main/java/com/info/controller/admin/AdminArticleController.java#L274-278` |
| 2 | !Constants.isProd() | 将 articleIds 数组转为 List 后调用 articleService.clearArticlesImg -> articleDao.clearArticlesImg -> articleMapper.clearArticlesImg 更新 xhy_article | xhy_article | 清理对应文章配图并返回受影响行数 articleCount | `xhy-info-service/src/main/java/com/info/controller/admin/AdminArticleController.java#L279-280`, `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L943-946`, `xhy-info-service/src/main/java/com/info/dao/impl/XhyArticleDaoImpl.java#L175-178`, `xhy-info-service/src/main/java/com/info/mapper/xml/XhyArticleMapper.xml#L25-33` |
| 3 | 数据库更新完成 | 组装返回 Map（status=1、articleCount、cosCount=0），返回 ResponseUtil.ok(map) | AdminArticleController#clearArticlesImg | 返回业务码 0 及受影响数量结果 | `xhy-info-service/src/main/java/com/info/controller/admin/AdminArticleController.java#L281-287` |

### 5.2 副作用汇总

- **db_write** `xhy_article`：在非生产环境下调用 articleMapper.clearArticlesImg 批量清除指定 shId 与 articleIds 在 xhy_article 中的配图信息（`xhy-info-service/src/main/java/com/info/controller/admin/AdminArticleController.java#L279-280`, `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L943-946`, `xhy-info-service/src/main/java/com/info/dao/impl/XhyArticleDaoImpl.java#L175-178`, `xhy-info-service/src/main/java/com/info/mapper/xml/XhyArticleMapper.xml#L25-33`）

### 5.3 边界条件与异常分支

- Constants.isProd() 返回 true（生产环境） → 直接返回 ResponseUtil.ok()（无数据体），不执行数据库清理操作（`xhy-info-service/src/main/java/com/info/controller/admin/AdminArticleController.java#L276-278`）
- 请求参数 delCos 传值非 0 → delCos 未参与逻辑分支，不会触发 COS 删除且 cosCount 恒返回 0（`xhy-info-service/src/main/java/com/info/controller/admin/AdminArticleController.java#L275-286`）

### 5.4 静态不可判定 / 待核实项

- Constants.isProd() 的环境判定配置来源未在源码切片中展开。
- XhyArticleMapper.xml#L25-33 中 clearArticlesImg 包含动态标签 foreach 与 if，具体 SQL 字段更新与判空逻辑未在源码切片中展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (UPDATE) | `xhy_article` | 无条件 | `articleMapper.clearArticlesImg(shId,articleIdList)` | `xhy-info-service/src/main/java/com/info/dao/impl/XhyArticleDaoImpl.java#L177` / XML `xhy-info-service/src/main/java/com/info/mapper/xml/XhyArticleMapper.xml#L25-33` |


**调用链源码切片索引**：

- `[L0 controller]` `com.info.controller.admin.AdminArticleController#clearArticlesImg(java.lang.Integer,java.lang.Integer[],java.lang.Integer)` → `xhy-info-service/src/main/java/com/info/controller/admin/AdminArticleController.java#L270-L288`
- `[L1 service]` `com.info.service.impl.ArticleServiceImpl#clearArticlesImg(java.lang.Integer,java.util.List)` → `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L943-L946`
- `[L2 service]` `com.info.dao.impl.XhyArticleDaoImpl#clearArticlesImg(java.lang.Integer,java.util.List)` → `xhy-info-service/src/main/java/com/info/dao/impl/XhyArticleDaoImpl.java#L175-L178`
