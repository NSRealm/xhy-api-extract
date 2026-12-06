# `GET /mina/wx/infoApp/news_events/getDetailByCategorySn` — 三级栏目，根据分类显示单篇文章

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-info-service` (`xhy-info-service`, 端口 `8096`) |
| 路由 ID | `0aac44cfeeb39d75` |
| 声明路径模板 | `/${minaCp.name}/wx/${application.prefix}/news_events/getDetailByCategorySn` |
| 解析后路径 | `/mina/wx/infoApp/news_events/getDetailByCategorySn` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.info.controller.wx.WxNewsEventsController#getDetailByCategorySn(java.lang.Integer,java.lang.Integer,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-info-service/src/main/java/com/info/controller/wx/WxNewsEventsController.java#L206-L213` |
| 行为复杂度 | `BRANCHED`（调用闭包方法数：4） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred); `${application.prefix}` → `infoApp` (local) |

> Javadoc: 三级栏目，根据分类显示单篇文章

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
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
| `query` | `shId` | `java.lang.Integer` | 是 | - |  |
| `query` | `categorySn` | `java.lang.Integer` | 是 | - |  |
| `query` | `branchId` | `java.lang.Integer` | 否 | `0` |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（2 处） |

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
      "properties": {
        "id": {
          "type": [
            "integer",
            "null"
          ],
          "description": "zp_article_content的id 两者相互对应"
        },
        "shId": {
          "type": [
            "integer",
            "null"
          ],
          "description": "商会id"
        },
        "categorySn": {
          "type": [
            "integer",
            "null"
          ]
        },
        "title": {
          "type": [
            "string",
            "null"
          ],
          "description": "标题"
        },
        "thumbImg": {
          "type": [
            "string",
            "null"
          ],
          "description": "标题配图"
        },
        "carouselImg": {
          "type": [
            "string",
            "null"
          ],
          "description": "视图轮播配图，空则官网轮播回退标题配图"
        },
        "foreword": {
          "type": [
            "string",
            "null"
          ],
          "description": "前言简介"
        },
        "publishTime": {
          "type": [
            "string",
            "null"
          ],
          "format": "date-time",
          "x-pattern": "yyyy-MM-dd HH:mm:ss",
          "description": "发布时间，或上线时间"
        },
        "publishStatus": {
          "type": [
            "integer",
            "null"
          ],
          "description": "发布的状态"
        },
        "isTop": {
          "type": [
            "integer",
            "null"
          ],
          "description": "是否置顶，0-不置顶，1-置顶，可以超过1，数值越大置顶越高"
        },
        "contentUrl": {
          "type": [
            "string",
            "null"
          ],
          "description": "cos文章链接"
        },
        "publicStatus": {
          "type": [
            "integer",
            "null"
          ],
          "description": "是否公开"
        },
        "branchId": {
          "type": [
            "integer",
            "null"
          ],
          "description": "分会id"
        },
        "questionnaireId": {
          "type": [
            "integer",
            "null"
          ],
          "description": "绑定的信息收集的id"
        },
        "wxCode": {
          "type": [
            "string",
            "null"
          ],
          "description": "新闻小程序码"
        },
        "hasPreview": {
          "type": [
            "integer",
            "null"
          ],
          "description": "是否预览"
        },
        "hasSync": {
          "type": [
            "integer",
            "null"
          ],
          "description": "是否同步到公众号"
        },
        "consoleFlag": {
          "type": [
            "integer",
            "null"
          ],
          "description": "1-经过控制台编辑过，0-只在小程序处理过"
        },
        "remoteUrl": {
          "type": [
            "string",
            "null"
          ],
          "description": "网络资源地址(文章支持加载网络资源地址)"
        },
        "resourceType": {
          "type": [
            "integer",
            "null"
          ],
          "description": "资源类型,0:外部文章,1:pdf,2:doc/docx,3:其它,4:直达音频"
        },
        "source": {
          "type": [
            "string",
            "null"
          ],
          "description": "文章来源"
        },
        "page": {
          "type": [
            "integer",
            "null"
          ],
          "description": "页数"
        },
        "oldHtmlId": {
          "type": [
            "string",
            "null"
          ],
          "description": "旧网站网页id(用于判断是否已搬运过)"
        },
        "showViews": {
          "type": [
            "boolean",
            "null"
          ],
          "description": "是否展示阅读人员列表"
        },
        "visible": {
          "type": [
            "integer",
            "null"
          ],
          "description": "是否可见,1官网可见、2小程序可见、3都可见"
        },
        "minaShowH5": {
          "type": [
            "boolean",
            "null"
          ],
          "description": "文章在小程序以h5页面展示"
        },
        "viewDisplay": {
          "type": [
            "integer",
            "null"
          ],
          "description": "浏览显示量"
        },
        "auditStatus": {
          "type": [
            "integer",
            "null"
          ],
          "description": "新闻审核状态 -1审核未通过 0待审核 1审核通过"
        },
        "rejectReason": {
          "type": [
            "string",
            "null"
          ],
          "description": "审核拒绝缘由"
        },
        "processId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer",
          "description": "当前最新的审核流程ID"
        },
        "commitUser": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer",
          "description": "提交人id"
        },
        "commitMember": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer",
          "description": "提交人memberId"
        },
        "syncEs": {
          "type": [
            "boolean",
            "null"
          ],
          "description": "是否已经同步es"
        },
        "deleted": {
          "type": [
            "boolean",
            "null"
          ],
          "description": "是否软删除1表示删除"
        },
        "createTime": {
          "type": [
            "string",
            "null"
          ],
          "format": "date-time",
          "x-pattern": "yyyy-MM-dd HH:mm:ss"
        },
        "updateTime": {
          "type": [
            "string",
            "null"
          ],
          "format": "date-time",
          "x-pattern": "yyyy-MM-dd HH:mm:ss"
        },
        "viewCount": {
          "type": [
            "integer",
            "null"
          ]
... (schema 已截断，完整结构见同名 JSON)
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：三级单篇栏目接口：先校验 shId、categorySn、branchId 对应的栏目是否存在且为单篇类型（isList == 0），随后查询 xhy_article 返回该栏目下的单篇文章详情（无文章时兜底返回空对象壳）。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 请求通过参数绑定校验后进入控制器方法 | 接收 GET 请求参数 shId（必填）、categorySn（必填）、branchId（默认 0），调用 articleService.getDetailByCategorySn(shId, categorySn, branchId) | com.info.controller.wx.WxNewsEventsController#getDetailByCategorySn, com.info.service.impl.ArticleServiceImpl#getDetailByCategorySn | 进入 ArticleServiceImpl#getDetailByCategorySn 方法 | `xhy-info-service/src/main/java/com/info/controller/wx/WxNewsEventsController.java#L210-L212` |
| 2 | 栏目不存在或 isList != 0 时中断并返回 businessCode 447 | 调用 categoryDao.getCategoryByCategorySn(shId, categorySn, branchId, 1) 查询栏目（shId、categorySn、type=1、branchId == null ? 0 : branchId）；若 category == null 抛出 ValidateException("未找到新闻栏目！")；若 category.getIsList() != 0 抛出 ValidateException("新闻栏目类型错误！") | XhyCategory, cn.hutool.core.exceptions.ValidateException | 校验通过并获得单篇类型栏目 category | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L1328-L1334`, `xhy-info-service/src/main/java/com/info/dao/impl/XhyCategoryDaoImpl.java#L72-L81` |
| 3 | 栏目校验通过后必然执行文章查询 | 调用 articleDao.getListByCategoryIds(shId, Collections.singletonList(category.getId()))，通过 articleMapper.getListByCategoryIds 从 xhy_article 查询文章列表并按 categoryId 聚合为 Map | xhy_article | 获得 categoryId 到 XhyArticleBo 的映射 articleMap | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L1336`, `xhy-info-service/src/main/java/com/info/dao/impl/XhyArticleDaoImpl.java#L54-L61`, `xhy-info-service/src/main/java/com/info/mapper/xml/XhyArticleMapper.xml#L39-L50` |
| 4 | 查询完成正常返回 | 取出 articleMap.get(category.getId())，若为 null 则新建空 XhyArticleBo；填充 categoryIds、categoryName 与 article（article.articleContent()），由 ResponseUtil.ok 包装返回 | XhyArticleBo, ResponseUtil.ok | 返回 HTTP 200、businessCode 0 的单篇文章详情 JSON | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L1337-L1344`, `xhy-info-service/src/main/java/com/info/controller/wx/WxNewsEventsController.java#L212` |

### 5.3 边界条件与异常分支

- 请求缺少必填参数 shId 或 categorySn，或参数类型转换失败 → 缺少必填参数返回 businessCode 443；类型转换或校验失败返回 businessCode 445。（`xhy-info-service/src/main/java/com/info/controller/wx/WxNewsEventsController.java#L211`）
- 按 shId、categorySn、branchId、type=1 未查询到栏目（category == null） → 抛出 ValidateException("未找到新闻栏目！")，返回 HTTP 200、businessCode 447。（`xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L1328-L1331`）
- 查询到的栏目 category.getIsList() != 0（非单篇文章栏目） → 抛出 ValidateException("新闻栏目类型错误！")，返回 HTTP 200、businessCode 447。（`xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L1332-L1334`）
- 该栏目下尚无对应文章（articleMap.get(category.getId()) == null） → 创建空 XhyArticleBo 对象并填充 categoryIds、categoryName 与 articleContent 后正常返回（businessCode 0）。（`xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L1337-L1343`）

### 5.4 静态不可判定 / 待核实项

- XhyArticleMapper.xml#L39-L50 包含 <foreach> 动态 SQL，具体联表与过滤条件未在源码切片中展开。
- XhyCategory 实体对应的底层表名未在 staticFacts.tablesRead 中列出，article.articleContent() 内部处理逻辑亦未在切片中展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_article` | 无条件 | `articleMapper.getListByCategoryIds(shId,categoryIds)` | `xhy-info-service/src/main/java/com/info/dao/impl/XhyArticleDaoImpl.java#L59` / XML `xhy-info-service/src/main/java/com/info/mapper/xml/XhyArticleMapper.xml#L39-50` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1329 if (category == null) | `new ValidateException("未找到新闻栏目！")` | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L1330` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1332 if (category.getIsList() != 0) | `new ValidateException("新闻栏目类型错误！")` | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L1333` |


**调用链源码切片索引**：

- `[L0 controller]` `com.info.controller.wx.WxNewsEventsController#getDetailByCategorySn(java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-info-service/src/main/java/com/info/controller/wx/WxNewsEventsController.java#L206-L213`
- `[L1 service]` `com.info.service.impl.ArticleServiceImpl#getDetailByCategorySn(java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L1326-L1345`
- `[L2 service]` `com.info.dao.impl.XhyCategoryDaoImpl#getCategoryByCategorySn(java.lang.Integer,java.lang.Integer,java.lang.Integer,int)` → `xhy-info-service/src/main/java/com/info/dao/impl/XhyCategoryDaoImpl.java#L72-L81`
- `[L2 service]` `com.info.dao.impl.XhyArticleDaoImpl#getListByCategoryIds(java.lang.Integer,java.util.List)` → `xhy-info-service/src/main/java/com/info/dao/impl/XhyArticleDaoImpl.java#L54-L61`
