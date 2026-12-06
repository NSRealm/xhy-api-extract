# `POST /admin/infoApp/chamber_guide/add` — 【商会简介】添加

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-info-service` (`xhy-info-service`, 端口 `8096`) |
| 路由 ID | `fbe0d1355adae6d9` |
| 声明路径模板 | `/admin/${application.prefix}/chamber_guide/add` |
| 解析后路径 | `/admin/infoApp/chamber_guide/add` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.info.controller.admin.AdminChamberGuideController#addChamberGuide(java.lang.Integer,com.info.entity.bo.XhyArticleBo,javax.servlet.http.HttpServletRequest)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-info-service/src/main/java/com/info/controller/admin/AdminChamberGuideController.java#L63-L74` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：24） |
| 路径占位符 | `${application.prefix}` → `infoApp` (local) |

> Javadoc: @return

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
| 100 | `idempotent` | `aop.idempotent` | 执行期间通过 Redis SETNX 实现并发互斥；抢锁失败立即拒绝，方法执行完毕（无论正常返回还是抛出异常）在 finally 中立即删除 Redis 锁键，不做完成后冷却窗口。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 155 | `tenant` | `tenant.info-set-sharding` | xhy-info-service 通过 ShardingSphere 对逻辑表 xhy_info_set 按 sh_id 做物理分表（租户 500 独占 xhy_info_set_500，其余租户共用 xhy_info_set_0），不提供自动行级租户隔离。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `modelAttribute` | `guide` | `com.info.entity.bo.XhyArticleBo` | 否 | - |  |

#### 请求对象展开：`guide` (`com.info.entity.bo.XhyArticleBo`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `id` | `java.lang.Integer` | 否 | - | zp_article_content的id 两者相互对应 |
| `shId` | `java.lang.Integer` | 否 | - | 商会id |
| `categorySn` | `java.lang.Integer` | 否 | - |  |
| `title` | `java.lang.String` | 否 | - | 标题 |
| `thumbImg` | `java.lang.String` | 否 | - | 标题配图 |
| `carouselImg` | `java.lang.String` | 否 | - | 视图轮播配图，空则官网轮播回退标题配图 |
| `foreword` | `java.lang.String` | 否 | - | 前言简介 |
| `publishTime` | `java.util.Date` | 否 | - | 发布时间，或上线时间 |
| `publishStatus` | `java.lang.Integer` | 否 | - | 发布的状态 |
| `isTop` | `java.lang.Integer` | 否 | - | 是否置顶，0-不置顶，1-置顶，可以超过1，数值越大置顶越高 |
| `contentUrl` | `java.lang.String` | 否 | - | cos文章链接 |
| `publicStatus` | `java.lang.Integer` | 否 | - | 是否公开 |
| `branchId` | `java.lang.Integer` | 否 | - | 分会id |
| `questionnaireId` | `java.lang.Integer` | 否 | - | 绑定的信息收集的id |
| `wxCode` | `java.lang.String` | 否 | - | 新闻小程序码 |
| `hasPreview` | `java.lang.Integer` | 否 | - | 是否预览 |
| `hasSync` | `java.lang.Integer` | 否 | - | 是否同步到公众号 |
| `consoleFlag` | `java.lang.Integer` | 否 | - | 1-经过控制台编辑过，0-只在小程序处理过 |
| `remoteUrl` | `java.lang.String` | 否 | - | 网络资源地址(文章支持加载网络资源地址) |
| `resourceType` | `java.lang.Integer` | 否 | - | 资源类型,0:外部文章,1:pdf,2:doc/docx,3:其它,4:直达音频 |
| `source` | `java.lang.String` | 否 | - | 文章来源 |
| `page` | `java.lang.Integer` | 否 | - | 页数 |
| `oldHtmlId` | `java.lang.String` | 否 | - | 旧网站网页id(用于判断是否已搬运过) |
| `showViews` | `java.lang.Boolean` | 否 | - | 是否展示阅读人员列表 |
| `visible` | `java.lang.Integer` | 否 | - | 是否可见,1官网可见、2小程序可见、3都可见 |
| `minaShowH5` | `java.lang.Boolean` | 否 | - | 文章在小程序以h5页面展示 |
| `viewDisplay` | `java.lang.Integer` | 否 | - | 浏览显示量 |
| `auditStatus` | `java.lang.Integer` | 否 | - | 新闻审核状态 -1审核未通过 0待审核 1审核通过 |
| `rejectReason` | `java.lang.String` | 否 | - | 审核拒绝缘由 |
| `processId` | `java.lang.Long` | 否 | - | 当前最新的审核流程ID |
| `commitUser` | `java.lang.Long` | 否 | - | 提交人id |
| `commitMember` | `java.lang.Long` | 否 | - | 提交人memberId |
| `syncEs` | `java.lang.Boolean` | 否 | - | 是否已经同步es |
| `deleted` | `java.lang.Boolean` | 否 | - | 是否软删除1表示删除 |
| `createTime` | `java.util.Date` | 否 | - |  |
| `updateTime` | `java.util.Date` | 否 | - |  |
| `viewCount` | `java.lang.Integer` | 否 | - |  |
| `branchName` | `java.lang.String` | 否 | - |  |
| `isNew` | `java.lang.Integer` | 否 | - |  |
| `sortOrder` | `java.lang.Integer` | 否 | - |  |
| `categoryId` | `java.lang.Integer` | 否 | - |  |
| `categoryName` | `java.lang.String` | 否 | - |  |
| `chamberName` | `java.lang.String` | 否 | - |  |
| `openOuterLink` | `boolean` | 否 | - | 是否打开外链 |
| `openAudioLink` | `boolean` | 否 | - | 是否直达音频（列表点击跳过正文进入音频页，仅小程序可见） |
| `categoryIds` | `java.util.List<java.lang.Integer>` | 否 | - |  |
| `tagId` | `java.lang.Integer` | 否 | - | 文章发布记录分类标签 |
| `memberId` | `java.lang.Long` | 否 | - | 提交人登录的memberId |
| `tag` | `java.lang.String` | 否 | - | 文章来源 |
| `collectInfoThumbImg` | `java.lang.String` | 否 | - |  |
| `article` | `java.lang.String` | 否 | - |  |
| `processUserBo` | `com.shy.common.process.ProcessUserBo` | 否 | - |  |
| `processUserBo.id` | `java.lang.Long` | 否 | - | 操作人ID |
| `processUserBo.processId` | `java.lang.Long` | 否 | - | 流程实例ID |
| `processUserBo.subjectId` | `java.lang.Long` | 否 | - |  |
| `processUserBo.name` | `java.lang.String` | 否 | - | 审批人姓名 |
| `processUserBo.mobile` | `java.lang.String` | 否 | - |  |
| `processUserBo.type` | `java.lang.String` | 否 | - | 审批人类型 |
| `processUserBo.isLeader` | `java.lang.Boolean` | 否 | - |  |
| `processUserBo.isChecker` | `java.lang.Boolean` | 否 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 参数绑定或 @Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端新增【商会简介】接口：在事务与 @Idempotent 幂等保护下，按是否传入 categoryIds 自动新建或更新栏目（xhy_category），随后保存文章（xhy_article）与文章栏目关联（xhy_article_category），按条件通过 Feign 查询流程配置与发起审批流，并清理导航及文章相关 Redis 缓存。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 收到 POST /admin/infoApp/chamber_guide/add 请求且通过管理端认证与签名校验 | 执行前置切面校验与 @Idempotent 并发防重幂等锁，注入 @RequestShId 租户 ID 并覆盖 guide.shId，随后进入 ArticleGuideServiceImpl#insertGuide 声明式事务（rollbackFor=Exception.class） | AdminChamberGuideController#addChamberGuide, ArticleGuideServiceImpl#insertGuide | 进入商会简介新增流程，缺失租户上下文则抛出 NoAuthorityException（业务码 426） | `xhy-info-service/src/main/java/com/info/controller/admin/AdminChamberGuideController.java#L67-L74`, `xhy-info-service/src/main/java/com/info/service/impl/ArticleGuideServiceImpl.java#L78-L80` |
| 2 | guide.getCategoryIds() == null | 调用 guide.chamberGuideToCategory() 并进入 CategoryServiceImpl#add 事务：校验栏目名称重复、读取 xhy_category 最大编号与已删除编号及最大排序号、计算 publishTerm、按需批量插入分支机构栏目，最后写入主栏目记录并清理导航缓存 PC_WEB_NAVIGATION / PC_WEB_EN_NAVIGATION，将生成的主键回填至 guide.categoryIds | xhy_category | 成功写入 xhy_category 并回填 categoryIds；若名称重复、栏目数量达上限或非列表栏目分配分支机构则抛出 ValidateException（业务码 447） | `xhy-info-service/src/main/java/com/info/service/impl/ArticleGuideServiceImpl.java#L81-L84`, `xhy-info-service/src/main/java/com/info/service/impl/CategoryServiceImpl.java#L311-L361`, `xhy-info-service/src/main/java/com/info/service/impl/CategoryServiceImpl.java#L363-L381`, `xhy-info-service/src/main/java/com/info/dao/impl/XhyCategoryDaoImpl.java#L193-L196`, `xhy-info-service/src/main/java/com/info/dao/impl/XhyCategoryDaoImpl.java#L200`, `xhy-info-service/src/main/java/com/info/dao/impl/XhyCategoryDaoImpl.java#L205`, `xhy-info-service/src/main/java/com/info/dao/impl/XhyCategoryDaoImpl.java#L345-L348` |
| 3 | guide.getCategoryIds() != null 且 (guide.getPublishStatus() != null \|\| guide.getCategoryName() != null) | 遍历 guide.categoryIds，构造仅含 id、online（取自 publishStatus）与 categoryName 的对象，调用 categoryDao.updateById 更新栏目记录 | xhy_category | 更新 xhy_category 对应栏目的上线状态与名称 | `xhy-info-service/src/main/java/com/info/service/impl/ArticleGuideServiceImpl.java#L85-L95` |
| 4 | 栏目处理完成后继续执行文章新增 | 调用 articleService.add(guide, request, false)：通过 tokenUtils 获取登录主体（失败抛 AuthorityExpiredException），初始化文章并设置 commitUser，在 transactionTemplate 事务中保存文章主记录并调用 addArticleCategory（校验 xhy_category 合法性后在 articleCategoryList != null 时批量插入关联记录） | xhy_article, xhy_article_category, xhy_category | 写入 xhy_article 与 xhy_article_category；若栏目不合法抛出 ValidateException（业务码 447） | `xhy-info-service/src/main/java/com/info/service/impl/ArticleGuideServiceImpl.java#L97`, `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L321-L335`, `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L360`, `xhy-info-service/src/main/java/com/info/entity/common/XhyBaseDaoImpl.java#L59`, `xhy-info-service/src/main/java/com/info/dao/impl/XhyCategoryDaoImpl.java#L53` |
| 5 | 文章保存后执行 startProcess(article, principal, false) | 在 startProcess 中更新文章信息；当 principal.getShId() > 0 时调用 Feign 接口 ChamberClient (/server/chamber/getProcessConfig) 获取流程配置；当 needAudit && publishStatus == 1 && processTemplateId > 0 时调用 Feign 接口 ProcessClient (/server/process/start) 发起审批并再次更新文章状态 | com.shy.common.client.ChamberClient (/server/chamber/getProcessConfig), com.shy.common.client.ProcessClient (/server/process/start), xhy_article | 按条件完成流程配置查询、审批流程发起及 xhy_article 更新 | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L338`, `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L369`, `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L386`, `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L396`, `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L401` |
| 6 | 文章保存与流程处理完成且未抛出异常 | 清理文章缓存 PC_ARTICLE_IDS 与 WX_HOME_NEWS，返回 insertGuide 后再次按前缀删除官网导航缓存 PC_WEB_NAVIGATION:{shId}:*，返回 ResponseUtil.ok(guide) | RedisUtil#batchDel, RedisUtil#del | 清理对应 Redis 缓存并返回 HTTP 200（业务码 0） | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L340-L343`, `xhy-info-service/src/main/java/com/info/service/impl/ArticleGuideServiceImpl.java#L98-L100`, `xhy-info-service/src/main/java/com/info/controller/admin/AdminChamberGuideController.java#L73` |

### 5.2 副作用汇总

- **db_write** `xhy_category`：当 guide.getCategoryIds() == null 时新增主栏目记录（并在满足分支机构条件时批量新增分支栏目）；当 guide.getCategoryIds() != null 且 publishStatus 或 categoryName 非空时按 ID 更新栏目上线状态与名称（`xhy-info-service/src/main/java/com/info/service/impl/ArticleGuideServiceImpl.java#L81-L95`, `xhy-info-service/src/main/java/com/info/service/impl/CategoryServiceImpl.java#L355`, `xhy-info-service/src/main/java/com/info/service/impl/CategoryServiceImpl.java#L380`）
- **db_write** `xhy_article`：在编程式事务中保存文章主记录，并在启动流程环节中更新文章记录（包含审批流启动后回写）（`xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L329`, `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L386`, `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L401`）
- **db_write** `xhy_article_category`：当 articleCategoryList != null 时，在编程式事务中批量写入文章与栏目的关联关系（`xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L332`, `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L360`）
- **feign_call** `GET /server/chamber/getProcessConfig (xhy-api)`：触发条件：principal.getShId() > 0；调用 com.shy.common.client.ChamberClient#getProcessConfig 获取租户流程配置（`xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L369`）
- **feign_call** `POST /server/process/start (xhy-api)`：触发条件：needAudit && publishStatus == 1 && processTemplateId > 0；调用 com.shy.common.client.ProcessClient#start 启动文章审批流程（`xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L396`）
- **redis_delete** `PC_WEB_NAVIGATION / PC_WEB_EN_NAVIGATION / PC_ARTICLE_IDS / WX_HOME_NEWS`：按前缀扫描删除 PC_WEB_NAVIGATION:{shId}:*、PC_WEB_EN_NAVIGATION:{shId}:*（新建栏目分支）、PC_ARTICLE_IDS{shId}* 缓存，并删除 WX_HOME_NEWS{shId} 缓存（`xhy-info-service/src/main/java/com/info/service/impl/CategoryServiceImpl.java#L357-L358`, `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L340-L341`, `xhy-info-service/src/main/java/com/info/service/impl/ArticleGuideServiceImpl.java#L98`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L109-L130`）

### 5.3 边界条件与异常分支

- 缺少或无法解析 @RequestShId 租户上下文（NoAuthorityException） → 由全局异常处理器返回 HTTP 200，业务码 426（`xhy-info-service/src/main/java/com/info/controller/admin/AdminChamberGuideController.java#L70`）
- 新建栏目时同租户、同父级、同类型下栏目名称重复（dbCategory != null && !dbCategory.getId().equals(category.getId())） → 抛出 ValidateException("栏目名称重复！")，业务码 447，事务回滚（`xhy-info-service/src/main/java/com/info/service/impl/CategoryServiceImpl.java#L306-L309`）
- 新建栏目时生成编号达到上限且无已删除栏目可复用（categorySn == null） → 抛出 ValidateException("栏目数量已达系统最大限制，无法继续添加！")，业务码 447，事务回滚（`xhy-info-service/src/main/java/com/info/service/impl/CategoryServiceImpl.java#L323-L329`）
- 新建栏目配置了分支机构且 branchShow 为 true，但 isList != 1 → 抛出 ValidateException("仅文章列表类型的栏目可分配给分支机构使用！")，业务码 447，事务回滚（`xhy-info-service/src/main/java/com/info/service/impl/CategoryServiceImpl.java#L370-L372`）
- articleService.add 中获取登录主体失败（authentication == null 或 token 为空且 mustExist 为 true） → 抛出 AuthorityExpiredException，当前事务回滚（`xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L59`, `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L135`）
- 保存文章栏目关联时，传入的 categoryIds 校验不合法 → 抛出 ValidateException("文章栏目不合法！")，业务码 447（`xhy-info-service/src/main/java/com/info/dao/impl/XhyCategoryDaoImpl.java#L53`）

### 5.4 静态不可判定 / 待核实项

- guide.chamberGuideToCategory()、article.initArticle()、addArticleCategory 及 startProcess 的完整方法体未在源码切片中展开，内部除 staticFacts 标注外的字段赋值细节无法静态确认。
- categoryDao.findByCategoryName 以及 XhyCategoryMapper.xml 的具体 SQL 语句未在源码切片中展开。
- @Idempotent 锁键的完整生成规则与超时配置未在切片中展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `xhy_category` | L86 if (guide.getPublishStatus() != null \|\| guide.getCategoryName() != null) | `categoryDao.updateById(category)` | `xhy-info-service/src/main/java/com/info/service/impl/ArticleGuideServiceImpl.java#L92` |
| `write` (DML) | `xhy_category` | L81 if (guide.getCategoryIds() == null) | `categoryDao.save(category)` | `xhy-info-service/src/main/java/com/info/service/impl/CategoryServiceImpl.java#L355` |
| `write` (DML) | `xhy_article` | 无条件 | `articleDao.save(article)` | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L329` |
| `read` (SELECT) | `xhy_category` | L323 if (categorySn == null) | `categoryMapper.getDeletedCategory(shId,parentSn)` | `xhy-info-service/src/main/java/com/info/dao/impl/XhyCategoryDaoImpl.java#L347` / XML `xhy-info-service/src/main/java/com/info/mapper/xml/XhyCategoryMapper.xml#L113-127` |
| `read` (SELECT) | `xhy_category` | L342 if (!parentSn.equals(0)) | `categoryMapper.selectPublishTermByCategorySn(categorySn,shId)` | `xhy-info-service/src/main/java/com/info/dao/impl/XhyCategoryDaoImpl.java#L195` / XML `xhy-info-service/src/main/java/com/info/mapper/xml/XhyCategoryMapper.xml#L88-95` |
| `write` (DML) | `xhy_category` | L81 if (guide.getCategoryIds() == null) | `categoryDao.batchInsert(categoryList)` | `xhy-info-service/src/main/java/com/info/service/impl/CategoryServiceImpl.java#L380` |
| `write` (DML) | `xhy_article_category` | L359 if (articleCategoryList != null) | `articleCategoryDao.batchInsert(articleCategoryList)` | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L360` |
| `write` (DML) | `xhy_article` | 无条件 | `articleDao.updateById(article)` | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L386` |
| `write` (DML) | `xhy_article` | L389 if (needAudit && publishStatus == 1 && processTemplateId > 0) | `articleDao.updateById(updateItem)` | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L401` |
| `read` (SELECT) | `xhy_category` | L81 if (guide.getCategoryIds() == null) | `categoryMapper.selectMaxCategory(shId,parentSn,type)` | `xhy-info-service/src/main/java/com/info/dao/impl/XhyCategoryDaoImpl.java#L205` / XML `xhy-info-service/src/main/java/com/info/mapper/xml/XhyCategoryMapper.xml#L105-112` |
| `read` (SELECT) | `xhy_category` | L81 if (guide.getCategoryIds() == null) | `categoryMapper.selectMaxOrderSort(shId,parentSn,branchId,type)` | `xhy-info-service/src/main/java/com/info/dao/impl/XhyCategoryDaoImpl.java#L200` / XML `xhy-info-service/src/main/java/com/info/mapper/xml/XhyCategoryMapper.xml#L96-104` |
| `read` (SELECT) | `xhy_category` | L50 if (CollUtil.isNotEmpty(categoryIds)) | `listByIds(idList)` | `xhy-info-service/src/main/java/com/info/entity/common/XhyBaseDaoImpl.java#L59` |

**跨服务 Feign 调用**：

| 目标服务 | 方法与路径 | 匹配状态 | 触发分支 | 调用位置 |
| --- | --- | --- | --- | --- |
| `xhy-api` | `GET /server/chamber/getProcessConfig` | `MATCHED` | L367 if (principal.getShId() > 0) | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L369` |
| `xhy-api` | `POST /server/process/start` | `MATCHED` | L389 if (needAudit && publishStatus == 1 && processTemplateId > 0) | `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L396` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L326 if (categorySn == null) | `new ValidateException("栏目数量已达系统最大限制，无法继续添加！")` | `xhy-info-service/src/main/java/com/info/service/impl/CategoryServiceImpl.java#L327` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L81 if (guide.getCategoryIds() == null) | `AssertUtils.error(dbCategory != null && !dbCategory.getId().equals(category.getId()),"栏目名称重复！")` | `xhy-info-service/src/main/java/com/info/service/impl/CategoryServiceImpl.java#L308` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L370 if (category.getIsList() != 1) | `new ValidateException("仅文章列表类型的栏目可分配给分支机构使用！")` | `xhy-info-service/src/main/java/com/info/service/impl/CategoryServiceImpl.java#L371` |
| `com.shy.common.exception.AuthorityExpiredException` | `-` | L58 if (authentication == null) | `new AuthorityExpiredException()` | `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L59` |
| `com.shy.common.exception.AuthorityExpiredException` | `-` | L134 if (mustExist && StringUtils.isBlank(token)) | `new AuthorityExpiredException()` | `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L135` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L50 if (CollUtil.isNotEmpty(categoryIds)) | `new ValidateException("文章栏目不合法！")` | `xhy-info-service/src/main/java/com/info/dao/impl/XhyCategoryDaoImpl.java#L53` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-info-service/src/main/java/com/info/service/impl/ArticleGuideServiceImpl.java#L78`), `@Transactional` (`xhy-info-service/src/main/java/com/info/service/impl/CategoryServiceImpl.java#L311`)
- **事件 / Redis / MQ 交互**：`batchDel` (`xhy-info-service/src/main/java/com/info/service/impl/ArticleGuideServiceImpl.java#L98`); `batchDel` (`xhy-info-service/src/main/java/com/info/service/impl/CategoryServiceImpl.java#L357`); `batchDel` (`xhy-info-service/src/main/java/com/info/service/impl/CategoryServiceImpl.java#L358`); `batchDel` (`xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L340`); `del` (`xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L341`); `execute` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L112`); `scan` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L117`); `delete` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L125`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L128`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L128`)

**调用链源码切片索引**：

- `[L0 controller]` `com.info.controller.admin.AdminChamberGuideController#addChamberGuide(java.lang.Integer,com.info.entity.bo.XhyArticleBo,javax.servlet.http.HttpServletRequest)` → `xhy-info-service/src/main/java/com/info/controller/admin/AdminChamberGuideController.java#L63-L74`
- `[L1 service]` `com.info.service.impl.ArticleGuideServiceImpl#insertGuide(com.info.entity.bo.XhyArticleBo,javax.servlet.http.HttpServletRequest)` → `xhy-info-service/src/main/java/com/info/service/impl/ArticleGuideServiceImpl.java#L78-L101`
- `[L2 service]` `com.info.service.impl.CategoryServiceImpl#add(com.info.entity.bo.XhyCategoryBo)` → `xhy-info-service/src/main/java/com/info/service/impl/CategoryServiceImpl.java#L311-L361`（条件：`L81 if (guide.getCategoryIds() == null)`）
- `[L2 service]` `com.info.service.impl.ArticleServiceImpl#add(com.info.entity.bo.XhyArticleBo,javax.servlet.http.HttpServletRequest,boolean)` → `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L321-L344`
- `[L2 other]` `com.shy.common.util.RedisUtil#batchDel(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L106-L130`
- `[L3 service]` `com.info.service.impl.CategoryServiceImpl#validCategoryName(com.info.entity.bo.XhyCategoryBo)` → `xhy-info-service/src/main/java/com/info/service/impl/CategoryServiceImpl.java#L306-L309`（条件：`L81 if (guide.getCategoryIds() == null)`）
- `[L3 service]` `com.info.service.impl.CategoryServiceImpl#selectMaxCategory(java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-info-service/src/main/java/com/info/service/impl/CategoryServiceImpl.java#L409-L411`（条件：`L81 if (guide.getCategoryIds() == null)`）
- `[L3 service]` `com.info.service.impl.CategoryServiceImpl#getCategorySn(java.lang.Integer,java.lang.Integer)` → `xhy-info-service/src/main/java/com/info/service/impl/CategoryServiceImpl.java#L383-L402`（条件：`L81 if (guide.getCategoryIds() == null)`）
- `[L3 service]` `com.info.dao.impl.XhyCategoryDaoImpl#getDeletedCategory(java.lang.Integer,java.lang.Integer)` → `xhy-info-service/src/main/java/com/info/dao/impl/XhyCategoryDaoImpl.java#L345-L348`（条件：`L323 if (categorySn == null)`）
- `[L3 service]` `com.info.service.impl.CategoryServiceImpl#selectMaxOrderSort(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-info-service/src/main/java/com/info/service/impl/CategoryServiceImpl.java#L404-L407`（条件：`L81 if (guide.getCategoryIds() == null)`）
- `[L3 service]` `com.info.dao.impl.XhyCategoryDaoImpl#selectPublishTermByCategorySn(java.lang.Integer,java.lang.Integer)` → `xhy-info-service/src/main/java/com/info/dao/impl/XhyCategoryDaoImpl.java#L193-L196`（条件：`L342 if (!parentSn.equals(0))`）
- `[L3 service]` `com.info.service.impl.CategoryServiceImpl#addCategoryToBranch(com.info.entity.bo.XhyCategoryBo)` → `xhy-info-service/src/main/java/com/info/service/impl/CategoryServiceImpl.java#L363-L381`（条件：`L81 if (guide.getCategoryIds() == null)`）
- `[L3 component]` `com.shy.common.util.TokenUtils#getPrincipal(javax.servlet.http.HttpServletRequest)` → `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L54-L62`
- `[L3 service]` `com.info.service.impl.ArticleServiceImpl#addArticleCategory(java.lang.Integer,java.lang.Integer,java.util.List)` → `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L346-L362`
- `[L3 service]` `com.info.service.impl.ArticleServiceImpl#startProcess(com.info.entity.bo.XhyArticleBo,com.shy.common.auth.entity.XhyPrincipal,boolean)` → `xhy-info-service/src/main/java/com/info/service/impl/ArticleServiceImpl.java#L364-L403`
- `[L3 other]` `com.shy.common.util.RedisUtil#del(java.lang.String[])` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L84-L104`
- `[L4 service]` `com.info.dao.impl.XhyCategoryDaoImpl#findByCategoryName(java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer)` → `xhy-info-service/src/main/java/com/info/dao/impl/XhyCategoryDaoImpl.java#L157-L167`（条件：`L81 if (guide.getCategoryIds() == null)`）
- `[L4 service]` `com.info.dao.impl.XhyCategoryDaoImpl#selectMaxCategory(java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-info-service/src/main/java/com/info/dao/impl/XhyCategoryDaoImpl.java#L203-L206`（条件：`L81 if (guide.getCategoryIds() == null)`）
- `[L4 service]` `com.info.dao.impl.XhyCategoryDaoImpl#selectMaxOrderSort(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-info-service/src/main/java/com/info/dao/impl/XhyCategoryDaoImpl.java#L198-L201`（条件：`L81 if (guide.getCategoryIds() == null)`）
- `[L4 component]` `com.shy.common.util.TokenUtils#getTokenKey(javax.servlet.http.HttpServletRequest,boolean)` → `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L124-L138`
- `[L4 service]` `com.info.dao.impl.XhyCategoryDaoImpl#checkCategory(java.util.List)` → `xhy-info-service/src/main/java/com/info/dao/impl/XhyCategoryDaoImpl.java#L48-L56`
- `[L4 service]` `com.info.dao.impl.XhyArticleCategoryDaoImpl#getCategoryIdsByArticleId(java.lang.Integer,java.lang.Integer)` → `xhy-info-service/src/main/java/com/info/dao/impl/XhyArticleCategoryDaoImpl.java#L75-L81`
- `[L5 component]` `com.shy.common.util.TokenUtils#resolveBearerToken(javax.servlet.http.HttpServletRequest)` → `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L108-L122`
- `[L5 dao]` `com.info.entity.common.XhyBaseDaoImpl#findByIds(java.util.Collection)` → `xhy-info-service/src/main/java/com/info/entity/common/XhyBaseDaoImpl.java#L57-L61`（条件：`L50 if (CollUtil.isNotEmpty(categoryIds))`）
