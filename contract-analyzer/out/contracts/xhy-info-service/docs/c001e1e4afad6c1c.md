# `GET /mina/wx/infoApp/news_events/getSingleArticleByCategorySn` — getSingleArticleByCategorySn

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-info-service` (`xhy-info-service`, 端口 `8096`) |
| 路由 ID | `c001e1e4afad6c1c` |
| 声明路径模板 | `/${minaCp.name}/wx/${application.prefix}/news_events/getSingleArticleByCategorySn` |
| 解析后路径 | `/mina/wx/infoApp/news_events/getSingleArticleByCategorySn` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.info.controller.wx.WxNewsEventsController#getSingleArticleByCategorySn(java.lang.Integer,java.lang.Integer,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-info-service/src/main/java/com/info/controller/wx/WxNewsEventsController.java#L87-L92` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：17） |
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
| `query` | `categorySn` | `java.lang.Integer` | 是 | - |  |
| `query` | `branchId` | `java.lang.Integer` | 否 | `0` |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 业务校验/异常抛出（2 处） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（4 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：会员端小程序按单篇文章栏目编码（isList=0）查询关联的首篇文章详情，校验栏目存在性及类型、文章存在性与租户归属后设置正文内容返回；通用 getDetail 中含 6 个受开关控制的 Feign 调用，但在本接口入参路径下这些开关均为 false 不会触发。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 请求进入 WxNewsEventsController#getSingleArticleByCategorySn | 接收 GET 请求并调用 articleService.getSingleArticleByCategorySn(shId, categorySn, branchId)（branchId 默认 0） | ArticleServiceImpl#getSingleArticleByCategorySn | 进入单篇文章栏目查询流程 | `xhy-info-service/src/main/java/com/info/controller/wx/WxNewsEventsController.java#L87-91` |
| 2 | 无条件执行栏目与关联文章 ID 查询 | 查询 XhyCategory（shId、categorySn、type=1、branchId 为 null 时按 0 查），校验栏目存在且 isList==0；再查询 XhyArticleCategory 获取该栏目下文章 ID 列表并取首个 articleId | XhyCategoryDaoImpl#getCategoryByCategorySn, XhyArticleCategoryDaoImpl#getArticleIdsByCategoryId | 栏目不存在或 isList!=0 时抛 ValidateException（业务码 447）；无关联文章时直接返回 null；否则取得 articleId | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L838-841`, `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L863-876`, `xhy-info-service/src/main/java/com/info/dao/impl/XhyCategoryDaoImpl.java#L76-80`, `xhy-info-service/src/main/java/com/info/dao/impl/XhyArticleCategoryDaoImpl.java#L54-58` |
| 3 | articleId != null | 调用 getDetail(shId, articleId, false, true, false, false) -> 10参 getDetail（checkAuth=false, withBranchName=false, withCategoryInfo=false, withContent=false, withCollectionInfo=false, withProcessUser=false, withTag=false），按 id 读取 xhy_article 并校验文章非空及租户归属（shId>0 且 article.shId!=0 且两者不等时报错） | xhy_article, ArticleServiceImpl#getDetail | 文章不存在或跨租户越权时抛 ValidateException（业务码 447）；否则获得文章实体 XhyArticleBo | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L842`, `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L202-203`, `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L217-225` |
| 4 | 10 参 getDetail 内部各布尔开关（当前入口全为 false，均未触发） | 在 10 参 getDetail 中存在按布尔开关保护的条件分支（本入口上述开关均传 false，以下分支仅在直接调用 getDetail 且条件成立时触发）：1）checkAuth && article.getPublicStatus()==2 时校验 userId 并调用 Feign com.shy.common.client.MemberClient#checkUserIdIsMember（/server/member/checkUserIdIsMember），不满足则抛 NoAuthorityException（426）；2）withBranchName 为 true 时在 setBranchName 调用 Feign com.shy.common.client.ChamberClient#getBranchName（/server/chamber/getBranchName）、条件调用 com.shy.common.client.ApiClient#getTagNameByIds（/server/classification/getTagNameByIds），以及在 Redis 未命中 Constants.ARTICLE_NEW_FLAG+shId 时调用 com.shy.common.client.ChamberClient#getGlobalConfig（/server/chamber/getGlobalConfig）并回写 Redis；3）withCategoryInfo 为 true 时读 xhy_article_category/xhy_category（XhyArticleCategoryMapper.xml#L5-18）；4）withCollectionInfo && questionnaireId>0 时调用 Feign com.shy.common.client.ApiClient#getQuestionnaireDetail（/server/questionnaire/getQuestionnaireDetail）；5）withProcessUser 为 true 且 processId!=null 时调用 Feign com.shy.common.client.ProcessClient#getCurOperateUserInfoByProcessId（/server/process/getCurOperateUserInfoByProcessId）；6）withTag 为 true 时查发布记录标签 | com.shy.common.client.MemberClient -> /server/member/checkUserIdIsMember, com.shy.common.client.ChamberClient -> /server/chamber/getBranchName, com.shy.common.client.ApiClient -> /server/classification/getTagNameByIds, com.shy.common.client.ChamberClient -> /server/chamber/getGlobalConfig, com.shy.common.client.ApiClient -> /server/questionnaire/getQuestionnaireDetail, com.shy.common.client.ProcessClient -> /server/process/getCurOperateUserInfoByProcessId | 10 参 getDetail 返回 articleBo | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L226-261`, `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L266-301`, `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L303-319`, `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L179-184`, `xhy-info-service/src/main/java/com/info/dao/impl/XhyArticleCategoryDaoImpl.java#L35`, `xhy-info-service/src/main/java/com/info/mapper/xml/XhyArticleCategoryMapper.xml#L5-18`, `xhy-info-service/src/main/java/com/info/dao/impl/XhyArticlePublishRecordDaoImpl.java#L43-48` |
| 5 | 10 参 getDetail 返回非空 articleBo | 回到 6 参 getDetail：若 articleBo.getCategoryIds() 非空则调用 categoryDao.findById 读取 xhy_category 设置 sortOrder，再执行 articleBo.setArticle(articleBo.articleContent())；最终由控制器 ResponseUtil.ok(detail) 包装返回 | xhy_category, WxNewsEventsController#getSingleArticleByCategorySn | 返回 HTTP 200、业务码 0 的文章详情 JSON（或空关联时 data 为 null） | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L204-210`, `xhy-info-service/src/main/java/com/info/controller/wx/WxNewsEventsController.java#L90-91` |

### 5.2 副作用汇总

- **feign** `com.shy.common.client.MemberClient -> /server/member/checkUserIdIsMember`：仅在通用 getDetail(10参) 满足 L226 if (checkAuth && article.getPublicStatus() == 2) 且 userId > 0 时调用 Feign com.shy.common.client.MemberClient#checkUserIdIsMember（/server/member/checkUserIdIsMember）；当前 getSingleArticleByCategorySn 入口传入 checkAuth=false，不会触发该调用（`xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L203`, `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L226-230`）
- **feign** `com.shy.common.client.ApiClient -> /server/questionnaire/getQuestionnaireDetail`：仅在通用 getDetail(10参) 满足 L244 if (withCollectionInfo && article.getQuestionnaireId() != null && article.getQuestionnaireId() > 0) 时调用 Feign com.shy.common.client.ApiClient#getQuestionnaireDetail（/server/questionnaire/getQuestionnaireDetail）；当前入口传入 withCollectionInfo=false，不会触发该调用（`xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L203`, `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L244-246`）
- **feign** `com.shy.common.client.ChamberClient -> /server/chamber/getBranchName`：仅在通用 getDetail(10参) 满足 L236 if (withBranchName) 时在 setBranchName 中调用 Feign com.shy.common.client.ChamberClient#getBranchName（/server/chamber/getBranchName）；当前入口传入 withBranchName=false，不会触发该调用（`xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L203`, `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L236-237`, `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L268`）
- **feign** `com.shy.common.client.ApiClient -> /server/classification/getTagNameByIds`：仅在通用 getDetail(10参) 满足 L236 if (withBranchName) 且 articleTagMap.values() 非空时在 setBranchName 中调用 Feign com.shy.common.client.ApiClient#getTagNameByIds（/server/classification/getTagNameByIds）；当前入口传入 withBranchName=false，不会触发该调用（`xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L203`, `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L236-237`, `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L275`）
- **feign** `com.shy.common.client.ChamberClient -> /server/chamber/getGlobalConfig`：仅在通用 getDetail(10参) 满足 L236 if (withBranchName) 且 Redis 未命中 Constants.ARTICLE_NEW_FLAG + shId 时在 getArticleNewFlag 中调用 Feign com.shy.common.client.ChamberClient#getGlobalConfig（/server/chamber/getGlobalConfig）并写入 Redis；当前入口传入 withBranchName=false，不会触发该调用（`xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L203`, `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L236-237`, `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L291-299`）
- **feign** `com.shy.common.client.ProcessClient -> /server/process/getCurOperateUserInfoByProcessId`：仅在通用 getDetail(10参) 满足 L249 if (withProcessUser) 且 L180 if (articleBo.getProcessId() != null) 时调用 Feign com.shy.common.client.ProcessClient#getCurOperateUserInfoByProcessId（/server/process/getCurOperateUserInfoByProcessId）；当前入口传入 withProcessUser=false，不会触发该调用（`xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L842`, `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L249-250`, `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L180-182`）

### 5.3 边界条件与异常分支

- 缺少必填请求参数 shId 或 categorySn（MissingServletRequestParameterException） → 由 GlobeExceptionHandler 拦截返回 HTTP 200、业务码 443（`xhy-info-service/src/main/java/com/info/controller/wx/WxNewsEventsController.java#L88-89`）
- 参数类型转换或校验失败（MethodArgumentTypeMismatchException） → 由 GlobeExceptionHandler 拦截返回 HTTP 200、业务码 445；非 String 类型 @RequestParam 空白串会被解析为 null（`xhy-info-service/src/main/java/com/info/controller/wx/WxNewsEventsController.java#L88-89`）
- 未找到栏目（category == null） → 抛出 ValidateException("未找到新闻栏目！")（HTTP 200、业务码 447）（`xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L865-867`）
- 栏目非单篇文章类型（category.getIsList() != 0） → 抛出 ValidateException("新闻栏目类型错误！")（HTTP 200、业务码 447）（`xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L868-870`）
- 栏目下尚未关联文章（CollUtil.isEmpty(articleIds)） → 返回 null，控制器经 ResponseUtil.ok(null) 返回 HTTP 200、业务码 0（`xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L872-874`, `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L839-841`）
- 根据 articleId 未查到文章（article == null）或非本协会文章（shId != null && shId > 0 && article.getShId() != null && article.getShId() != 0 && !Objects.equals(article.getShId(), shId)） → 抛出 ValidateException("文章不存在!")（HTTP 200、业务码 447）（`xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L218-225`）
- 在通用 getDetail 中当 checkAuth && article.getPublicStatus() == 2 时（本接口入口传入 checkAuth=false 故不触发），若 userId <= 0 或非会员（!isMember） → 抛出 NoAuthorityException()（HTTP 200、业务码 426）（`xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L226-234`）

### 5.4 静态不可判定 / 待核实项

- XhyArticleCategoryMapper.xml#L5-18 的具体 SQL 细节及 articleBo.articleContent() 内部实现未在 sourceSlices 中展开。
- 下游 6 个 Feign 接口在 xhy-api 中的具体实现未在切片中展开。
- 由于 6 参 getDetail 传入 withCategoryInfo=false，articleBo.getCategoryIds() 是否会在其他位置被赋值从而触发 L204-208 的 categoryDao.findById 静态无法完全确定。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_category` | L204 if (CollUtil.isNotEmpty(articleBo.getCategoryIds())) | `categoryDao.findById(categoryId)` | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L206` |
| `read` (SELECT) | `xhy_article` | 无条件 | `articleDao.findById(id)` | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L217` |
| `read` (SELECT) | `xhy_article_category` | L239 if (withCategoryInfo) | `articleCategoryMapper.getCategoryInfoByArticleId(articleIds)` | `xhy-info-service/src/main/java/com/info/dao/impl/XhyArticleCategoryDaoImpl.java#L35` / XML `xhy-info-service/src/main/java/com/info/mapper/xml/XhyArticleCategoryMapper.xml#L5-18` |
| `read` (SELECT) | `xhy_category` | L239 if (withCategoryInfo) | `articleCategoryMapper.getCategoryInfoByArticleId(articleIds)` | `xhy-info-service/src/main/java/com/info/dao/impl/XhyArticleCategoryDaoImpl.java#L35` / XML `xhy-info-service/src/main/java/com/info/mapper/xml/XhyArticleCategoryMapper.xml#L5-18` |

**跨服务 Feign 调用**：

| 目标服务 | 方法与路径 | 匹配状态 | 触发分支 | 调用位置 |
| --- | --- | --- | --- | --- |
| `xhy-api` | `GET /server/member/checkUserIdIsMember` | `MATCHED` | L226 if (checkAuth && article.getPublicStatus() == 2) | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L230` |
| `xhy-api` | `GET /server/questionnaire/getQuestionnaireDetail` | `MATCHED` | L244 if (withCollectionInfo && article.getQuestionnaireId() != null && article.getQuestionnaireId() > 0) | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L245` |
| `xhy-api` | `GET /server/chamber/getBranchName` | `MATCHED` | L236 if (withBranchName) | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L268` |
| `xhy-api` | `GET /server/classification/getTagNameByIds` | `MATCHED` | L236 if (withBranchName) | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L275` |
| `xhy-api` | `GET /server/process/getCurOperateUserInfoByProcessId` | `MATCHED` | L180 if (articleBo.getProcessId() != null) | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L181` |
| `xhy-api` | `GET /server/chamber/getGlobalConfig` | `MATCHED` | L236 if (withBranchName) | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L294` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L865 if (category == null) | `new ValidateException("未找到新闻栏目！")` | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L866` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L868 if (category.getIsList() != 0) | `new ValidateException("新闻栏目类型错误！")` | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L869` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L218 if (article == null) | `new ValidateException("文章不存在!")` | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L219` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L222 if (shId != null && shId > 0 && article.getShId() != null && article.getShId() != 0 && !Objects.equals(a...) | `new ValidateException("文章不存在!")` | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L224` |
| `com.shy.common.exception.NoAuthorityException` | `426` | L227 if (userId == null \|\| userId <= 0) | `new NoAuthorityException()` | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L228` |
| `com.shy.common.exception.NoAuthorityException` | `426` | L231 if (!isMember) | `new NoAuthorityException()` | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L232` |

- **事件 / Redis / MQ 交互**：`hasKey` (`xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L291`); `get` (`xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L292`); `set` (`xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L299`); `hasKey` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L76`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L80`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L80`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L165`)

**调用链源码切片索引**：

- `[L0 controller]` `com.info.controller.wx.WxNewsEventsController#getSingleArticleByCategorySn(java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-info-service/src/main/java/com/info/controller/wx/WxNewsEventsController.java#L87-L92`
- `[L1 service]` `com.info.service.impl.ArticleServiceImpl#getSingleArticleByCategorySn(java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L836-L843`
- `[L2 service]` `com.info.service.impl.ArticleServiceImpl#getSingleArticleIdByCategorySn(java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L863-L876`
- `[L2 service]` `com.info.service.impl.ArticleServiceImpl#getDetail(java.lang.Integer,java.lang.Integer,boolean,boolean,boolean,boolean)` → `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L201-L211`
- `[L3 service]` `com.info.dao.impl.XhyCategoryDaoImpl#getCategoryByCategorySn(java.lang.Integer,java.lang.Integer,java.lang.Integer,int)` → `xhy-info-service/src/main/java/com/info/dao/impl/XhyCategoryDaoImpl.java#L72-L81`
- `[L3 service]` `com.info.dao.impl.XhyArticleCategoryDaoImpl#getArticleIdsByCategoryId(java.lang.Integer,java.lang.Integer)` → `xhy-info-service/src/main/java/com/info/dao/impl/XhyArticleCategoryDaoImpl.java#L53-L59`
- `[L3 service]` `com.info.service.impl.ArticleServiceImpl#getDetail(java.lang.Integer,java.lang.Integer,java.lang.Long,boolean,boolean,boolean,boolean,boolean,boolean,boolean)` → `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L213-L264`
- `[L4 service]` `com.info.service.impl.ArticleServiceImpl#setBranchName(java.lang.Integer,java.util.List)` → `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L266-L287`（条件：`L236 if (withBranchName)`）
- `[L4 service]` `com.info.service.impl.ArticleServiceImpl#setCategoryInfo(java.util.List)` → `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L303-L319`（条件：`L239 if (withCategoryInfo)`）
- `[L4 service]` `com.info.service.impl.ArticleServiceImpl#setProcessUser(com.info.entity.bo.XhyArticleBo)` → `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L179-L184`（条件：`L249 if (withProcessUser)`）
- `[L4 service]` `com.info.dao.impl.XhyArticlePublishRecordDaoImpl#getByArticleId(java.lang.Integer)` → `xhy-info-service/src/main/java/com/info/dao/impl/XhyArticlePublishRecordDaoImpl.java#L43-L48`（条件：`L253 if (withTag)`）
- `[L5 service]` `com.info.service.impl.ArticleServiceImpl#getArticleNewFlag(java.lang.Integer)` → `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L289-L301`（条件：`L236 if (withBranchName)`）
- `[L5 service]` `com.info.dao.impl.XhyArticlePublishRecordDaoImpl#getByArticleIds(java.lang.Integer,java.util.List)` → `xhy-info-service/src/main/java/com/info/dao/impl/XhyArticlePublishRecordDaoImpl.java#L28-L36`（条件：`L236 if (withBranchName)`）
- `[L5 service]` `com.info.dao.impl.XhyArticleCategoryDaoImpl#getCategoryInfoByArticleId(java.util.List)` → `xhy-info-service/src/main/java/com/info/dao/impl/XhyArticleCategoryDaoImpl.java#L33-L36`（条件：`L239 if (withCategoryInfo)`）
- `[L6 other]` `com.shy.common.util.RedisUtil#hasKey(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L68-L82`（条件：`L236 if (withBranchName)`）
- `[L6 other]` `com.shy.common.util.RedisUtil#get(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146`（条件：`L291 if (redisUtil.hasKey(key))`）
- `[L6 other]` `com.shy.common.util.RedisUtil#set(java.lang.String,java.lang.Object)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L156-L174`（条件：`L236 if (withBranchName)`）
