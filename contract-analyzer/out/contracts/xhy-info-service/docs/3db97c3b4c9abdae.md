# `GET /mina/wx/infoApp/news_events/list_by_categorySn` — 获取新闻列表

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-info-service` (`xhy-info-service`, 端口 `8096`) |
| 路由 ID | `3db97c3b4c9abdae` |
| 声明路径模板 | `/${minaCp.name}/wx/${application.prefix}/news_events/list_by_categorySn` |
| 解析后路径 | `/mina/wx/infoApp/news_events/list_by_categorySn` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.info.controller.wx.WxNewsEventsController#getListByCategorySn(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-info-service/src/main/java/com/info/controller/wx/WxNewsEventsController.java#L94-L102` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：11） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred); `${application.prefix}` → `infoApp` (local) |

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
| `query` | `categorySn` | `java.lang.Integer` | 否 | `13` |  |
| `query` | `page` | `java.lang.Integer` | 是 | - |  |
| `query` | `branchId` | `java.lang.Integer` | 否 | - |  |
| `query` | `limit` | `java.lang.Integer` | 是 | - |  |
| `query` | `title` | `java.lang.String` | 否 | - |  |
| `query` | `tagId` | `java.lang.Integer` | 否 | - |  |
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
      "properties": {
        "countId": {
          "type": [
            "string",
            "null"
          ]
        },
        "current": {
          "type": "string",
          "x-javaType": "J",
          "x-jacksonRule": "CustomLongSerializer"
        },
        "maxLimit": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer"
        },
        "optimizeCountSql": {
          "type": "boolean"
        },
        "orders": {
          "type": "array",
          "items": {
            "x-javaType": "com.baomidou.mybatisplus.core.metadata.OrderItem"
          }
        },
        "searchCount": {
          "type": "boolean"
        },
        "size": {
          "type": "string",
          "x-javaType": "J",
          "x-jacksonRule": "CustomLongSerializer"
        },
        "total": {
          "type": "integer",
          "x-javaType": "J"
        },
        "pages": {
          "type": "string",
          "x-javaType": "J",
          "x-jacksonRule": "CustomLongSerializer"
        },
        "list": {
          "type": "array",
          "items": {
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
           
... (schema 已截断，完整结构见同名 JSON)
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：会员端小程序按栏目编码（默认 13）、分协会、标题关键字与标签分页查询已发布小程序可见新闻文章列表，并通过 Redis 缓存与三次 Feign 调用（分协会名称、全局配置、标签名称）回填分协会名、标签及“最新”标识。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 请求进入 WxNewsEventsController#getListByCategorySn | 接收 GET 请求并调用 articleService.getListByCategorySn(shId, categorySn, page, limit, branchId, title, tagId, type)（categorySn 默认 13） | ArticleServiceImpl#getListByCategorySn | 进入新闻文章列表查询流程 | `xhy-info-service/src/main/java/com/info/controller/wx/WxNewsEventsController.java#L94-101` |
| 2 | 无条件执行栏目筛选，并在 type 匹配三级列表枚举时过滤非 6 位栏目号 | 查询 XhyCategory 获取叶子栏目 categorySn 列表（条件：shId、type=1、categorySn 不在 CategoryEnum.specialColumnSet()、isList=1、online=1、publishTerm 在 Constants.MNP_VISIBLE_LIST 中；当 parentSn != null && parentSn != 0 时追加 likeRight(categorySn, parentSn)）；若 type 等于 HomeIconEnum.CATEGORY_LIST_THIRD.getType() 则移除 <= 99999 的栏目编号 | XhyCategoryDaoImpl#getLeaveList | 得到待查询的文章栏目编码集合 leaveList | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L734-739`, `xhy-info-service/src/main/java/com/info/dao/impl/XhyCategoryDaoImpl.java#L87-98`, `xhy-info-service/src/main/java/com/info/dao/impl/XhyCategoryDaoImpl.java#L393-401` |
| 3 | 无条件执行文章分页检索 | 若 title 非空白则包裹为 "%"+title+"%"，调用 articleMapper.getByTitle 分页读取 xhy_article、xhy_article_category、xhy_category、xhy_article_publish_record（publishStatus=1、showEmptyTitle=false、mnpVisibleList=Constants.MNP_VISIBLE_LIST、isAdmin=false） | XhyArticleDaoImpl#getByTitle, xhy_article, xhy_article_category, xhy_category, xhy_article_publish_record | 获得分页文章列表 XhyPage<XhyArticleBo> | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L741-742`, `xhy-info-service/src/main/java/com/info/dao/impl/XhyArticleDaoImpl.java#L159-167`, `xhy-info-service/src/main/java/com/info/mapper/xml/XhyArticleMapper.xml#L238-313` |
| 4 | 进入 setBranchName 流程 | 在 setBranchName -> getArticleNewFlag 中检查 Redis 键 Constants.ARTICLE_NEW_FLAG + shId：命中则直接读取；未命中（!redisUtil.hasKey(key)）则调用 Feign com.shy.common.client.ChamberClient#getGlobalConfig（/server/chamber/getGlobalConfig）取 articleNewFlag（缺省为 7）并写入 Redis | RedisUtil, com.shy.common.client.ChamberClient -> /server/chamber/getGlobalConfig | 确定判断文章是否“最新”的天数阈值 articleNewFlag | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L267`, `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L289-301`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L74-81`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L140-145`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L163-173` |
| 5 | 无条件调用分协会名称与发布记录查询，tagId 集合非空时调用标签名称查询 | 调用 Feign com.shy.common.client.ChamberClient#getBranchName（/server/chamber/getBranchName）获取分协会名称映射；根据文章 ID 列表查询 XhyArticlePublishRecord 提取 articleId->tagId 映射，若存在非空 tagId（CollUtil.isNotEmpty(articleTagMap.values())）则调用 Feign com.shy.common.client.ApiClient#getTagNameByIds（/server/classification/getTagNameByIds）获取标签名；遍历文章计算 isNew（publishTime + articleNewFlag 天是否晚于当前时间）并回填 tag、tagId、branchName | com.shy.common.client.ChamberClient -> /server/chamber/getBranchName, XhyArticlePublishRecordDaoImpl#getByArticleIds, com.shy.common.client.ApiClient -> /server/classification/getTagNameByIds | 完成文章列表的扩展字段装配并返回 ResponseUtil.ok(articles)（HTTP 200、业务码 0） | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L268-286`, `xhy-info-service/src/main/java/com/info/dao/impl/XhyArticlePublishRecordDaoImpl.java#L29-35` |

### 5.2 副作用汇总

- **feign** `com.shy.common.client.ChamberClient -> /server/chamber/getGlobalConfig`：当 Redis 中不存在键 Constants.ARTICLE_NEW_FLAG + shId（!redisUtil.hasKey(key)）时，调用 Feign 客户端 com.shy.common.client.ChamberClient#getGlobalConfig（路径 /server/chamber/getGlobalConfig）获取全局配置中的 articleNewFlag（默认 7）（`xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L291-298`）
- **redis** `Constants.ARTICLE_NEW_FLAG + shId`：当 Redis 中不存在键 Constants.ARTICLE_NEW_FLAG + shId（!redisUtil.hasKey(key)）时，通过 redisUtil.set(key, newFlag) 将文章“最新”天数阈值写入 Redis 缓存（`xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L299`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L163-166`）
- **feign** `com.shy.common.client.ChamberClient -> /server/chamber/getBranchName`：在 setBranchName 中无条件调用 Feign 客户端 com.shy.common.client.ChamberClient#getBranchName（路径 /server/chamber/getBranchName）获取分协会名称映射（`xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L268`）
- **feign** `com.shy.common.client.ApiClient -> /server/classification/getTagNameByIds`：当文章关联的发布记录存在非空 tagId（CollUtil.isNotEmpty(articleTagMap.values())）时，调用 Feign 客户端 com.shy.common.client.ApiClient#getTagNameByIds（路径 /server/classification/getTagNameByIds）查询标签名称映射（`xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L275`）

### 5.3 边界条件与异常分支

- 缺少必填请求参数 shId、page 或 limit（MissingServletRequestParameterException） → 由 GlobeExceptionHandler 拦截返回 HTTP 200、业务码 443（`xhy-info-service/src/main/java/com/info/controller/wx/WxNewsEventsController.java#L96-97`）
- 参数类型转换或校验失败（MethodArgumentTypeMismatchException） → 由 GlobeExceptionHandler 拦截返回 HTTP 200、业务码 445；非 String 类型 @RequestParam 空白串会被解析为 null（`xhy-info-service/src/main/java/com/info/controller/wx/WxNewsEventsController.java#L96-99`）
- title 为非空白字符串（StringUtils.isNotBlank(title)） → 对 title 前后拼接 % 进行模糊查询参数传入 articleMapper.getByTitle（`xhy-info-service/src/main/java/com/info/dao/impl/XhyArticleDaoImpl.java#L163-165`）
- 查询到的文章列表为空（articles.isEmpty()） → articlePublishRecordDao.getByArticleIds 直接返回空列表（0 容量 ArrayList），articleTagMap 为空，不会调用 apiClient.getTagNameByIds；但仍会执行 getArticleNewFlag 和 chamberClient.getBranchName（`xhy-info-service/src/main/java/com/info/dao/impl/XhyArticlePublishRecordDaoImpl.java#L30-32`, `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L275`）

### 5.4 静态不可判定 / 待核实项

- XhyArticleMapper.xml#L238-313 含动态 <foreach> 与 <if> 标签，具体 SQL 条件拼接细节未在 sourceSlices 中展开。
- CategoryEnum.specialColumnSet()、HomeIconEnum.CATEGORY_LIST_THIRD.getType()、Constants.MNP_VISIBLE_LIST、Constants.ARTICLE_NEW_FLAG 的具体常量值未在切片中展开。
- 下游 xhy-api 服务三个 Feign 接口（/server/chamber/getBranchName、/server/classification/getTagNameByIds、/server/chamber/getGlobalConfig）内部实现未在切片中展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_article` | 无条件 | `articleMapper.getByTitle(new XhyPage<>(page,size),shId,title,publishStatus,leaveList,branchId,showEmptyTitle,mnpVisibleList,isAdmin,tagId)` | `xhy-info-service/src/main/java/com/info/dao/impl/XhyArticleDaoImpl.java#L166` / XML `xhy-info-service/src/main/java/com/info/mapper/xml/XhyArticleMapper.xml#L238-313` |
| `read` (SELECT) | `xhy_article_category` | 无条件 | `articleMapper.getByTitle(new XhyPage<>(page,size),shId,title,publishStatus,leaveList,branchId,showEmptyTitle,mnpVisibleList,isAdmin,tagId)` | `xhy-info-service/src/main/java/com/info/dao/impl/XhyArticleDaoImpl.java#L166` / XML `xhy-info-service/src/main/java/com/info/mapper/xml/XhyArticleMapper.xml#L238-313` |
| `read` (SELECT) | `xhy_category` | 无条件 | `articleMapper.getByTitle(new XhyPage<>(page,size),shId,title,publishStatus,leaveList,branchId,showEmptyTitle,mnpVisibleList,isAdmin,tagId)` | `xhy-info-service/src/main/java/com/info/dao/impl/XhyArticleDaoImpl.java#L166` / XML `xhy-info-service/src/main/java/com/info/mapper/xml/XhyArticleMapper.xml#L238-313` |
| `read` (SELECT) | `xhy_article_publish_record` | 无条件 | `articleMapper.getByTitle(new XhyPage<>(page,size),shId,title,publishStatus,leaveList,branchId,showEmptyTitle,mnpVisibleList,isAdmin,tagId)` | `xhy-info-service/src/main/java/com/info/dao/impl/XhyArticleDaoImpl.java#L166` / XML `xhy-info-service/src/main/java/com/info/mapper/xml/XhyArticleMapper.xml#L238-313` |

**跨服务 Feign 调用**：

| 目标服务 | 方法与路径 | 匹配状态 | 触发分支 | 调用位置 |
| --- | --- | --- | --- | --- |
| `xhy-api` | `GET /server/chamber/getBranchName` | `MATCHED` | 无条件 | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L268` |
| `xhy-api` | `GET /server/classification/getTagNameByIds` | `MATCHED` | 无条件 | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L275` |
| `xhy-api` | `GET /server/chamber/getGlobalConfig` | `MATCHED` | 无条件 | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L294` |

- **事件 / Redis / MQ 交互**：`hasKey` (`xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L291`); `get` (`xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L292`); `set` (`xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L299`); `hasKey` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L76`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L80`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L80`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L165`)

**调用链源码切片索引**：

- `[L0 controller]` `com.info.controller.wx.WxNewsEventsController#getListByCategorySn(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer)` → `xhy-info-service/src/main/java/com/info/controller/wx/WxNewsEventsController.java#L94-L102`
- `[L1 service]` `com.info.service.impl.ArticleServiceImpl#getListByCategorySn(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer)` → `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L731-L747`
- `[L2 service]` `com.info.dao.impl.XhyCategoryDaoImpl#getLeaveList(java.lang.Integer,java.lang.Integer,java.lang.Integer,int)` → `xhy-info-service/src/main/java/com/info/dao/impl/XhyCategoryDaoImpl.java#L83-L98`
- `[L2 service]` `com.info.dao.impl.XhyArticleDaoImpl#getByTitle(java.lang.Integer,java.lang.String,java.lang.Integer,java.util.List,java.lang.Integer,boolean,java.util.List,boolean,java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-info-service/src/main/java/com/info/dao/impl/XhyArticleDaoImpl.java#L158-L168`
- `[L2 service]` `com.info.service.impl.ArticleServiceImpl#setBranchName(java.lang.Integer,java.util.List)` → `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L266-L287`
- `[L3 service]` `com.info.dao.impl.XhyCategoryDaoImpl#setPublishTerm4Criteria(com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper,java.lang.Integer)` → `xhy-info-service/src/main/java/com/info/dao/impl/XhyCategoryDaoImpl.java#L393-L401`
- `[L3 service]` `com.info.service.impl.ArticleServiceImpl#getArticleNewFlag(java.lang.Integer)` → `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L289-L301`
- `[L3 service]` `com.info.dao.impl.XhyArticlePublishRecordDaoImpl#getByArticleIds(java.lang.Integer,java.util.List)` → `xhy-info-service/src/main/java/com/info/dao/impl/XhyArticlePublishRecordDaoImpl.java#L28-L36`
- `[L4 other]` `com.shy.common.util.RedisUtil#hasKey(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L68-L82`
- `[L4 other]` `com.shy.common.util.RedisUtil#get(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146`（条件：`L291 if (redisUtil.hasKey(key))`）
- `[L4 other]` `com.shy.common.util.RedisUtil#set(java.lang.String,java.lang.Object)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L156-L174`
