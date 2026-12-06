# `POST /admin/infoApp/chamber_guide/update` — 【商会简介】修改

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-info-service` (`xhy-info-service`, 端口 `8096`) |
| 路由 ID | `f3ae0f95afc6db83` |
| 声明路径模板 | `/admin/${application.prefix}/chamber_guide/update` |
| 解析后路径 | `/admin/infoApp/chamber_guide/update` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.info.controller.admin.AdminChamberGuideController#update(java.lang.Integer,com.info.entity.bo.XhyArticleBo)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-info-service/src/main/java/com/info/controller/admin/AdminChamberGuideController.java#L77-L91` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：3） |
| 路径占位符 | `${application.prefix}` → `infoApp` (local) |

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
| `return` | 200 | `443` | `application/json` | `json` |  |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 参数绑定或 @Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（1 处） |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": "object",
  "properties": {
    "errno": {
      "const": 443
    },
    "errmsg": {
      "const": "参数不对"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端修改【商会简介】接口：覆盖租户 shId 并校验主键 id 非空后，在事务内校验文章存在性与租户归属，更新 xhy_article 内容及 xhy_category 关联栏目的上线状态与名称，最后批量清理官网导航 Redis 缓存。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 收到 POST /admin/infoApp/chamber_guide/update 请求 | 通过管理端认证、签名校验及请求体缓存过滤后，注入 @RequestShId Integer shId 并覆盖 guide.shId；检查 guide.getId() == null 则返回 badArgument()，若 branchId == null 则设为 0 | AdminChamberGuideController#update | 租户注入缺失返回业务码 426，id 为空返回业务码 443，否则进入修改服务 | `xhy-info-service/src/main/java/com/info/controller/admin/AdminChamberGuideController.java#L77-L87` |
| 2 | guide.getId() != null | 进入 @Transactional(rollbackFor=Exception.class) 事务方法 ArticleGuideServiceImpl#update，调用 articleDao.findById(article.getId()) 查询 xhy_article 并校验归属当前租户 | xhy_article | 文章不存在或跨租户时抛出 ValidateException("文章不存在或无操作权限")（业务码 447） | `xhy-info-service/src/main/java/com/info/controller/admin/AdminChamberGuideController.java#L89`, `xhy-info-service/src/main/java/com/info/service/impl/ArticleGuideServiceImpl.java#L116-L122` |
| 3 | 租户归属校验通过 | 设置 syncEs=false 与 updateTime，调用 articleDao.updateById 更新 xhy_article；遍历 article.getCategoryIds() 调用 categoryDao.updateById 同步更新 xhy_category 的 online 与 categoryName | xhy_article, xhy_category | 完成 xhy_article 与 xhy_category 更新 | `xhy-info-service/src/main/java/com/info/service/impl/ArticleGuideServiceImpl.java#L123-L133` |
| 4 | 数据库更新完成且无异常 | 调用 redisUtil.batchDel(Constants.PC_WEB_NAVIGATION + article.getShId() + ":") 清理官网导航 Redis 缓存，返回 ResponseUtil.ok() | RedisUtil#batchDel | 清理 Redis 缓存并返回 HTTP 200（业务码 0） | `xhy-info-service/src/main/java/com/info/service/impl/ArticleGuideServiceImpl.java#L135-L137`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L109-L130`, `xhy-info-service/src/main/java/com/info/controller/admin/AdminChamberGuideController.java#L90` |

### 5.2 副作用汇总

- **db_write** `xhy_article`：设置 syncEs=false、updateTime=new Date() 并调用 articleDao.updateById(article) 更新文章主表记录（`xhy-info-service/src/main/java/com/info/service/impl/ArticleGuideServiceImpl.java#L123-L125`）
- **db_write** `xhy_category`：遍历 article.getCategoryIds()，更新对应栏目的 online（取自 publishStatus）与 categoryName（`xhy-info-service/src/main/java/com/info/service/impl/ArticleGuideServiceImpl.java#L127-L133`）
- **redis_delete** `PC_WEB_NAVIGATION:{shId}:*`：通过 SCAN + DELETE 批量清理前缀为 Constants.PC_WEB_NAVIGATION + article.getShId() + ":" 的官网导航 Redis 缓存（`xhy-info-service/src/main/java/com/info/service/impl/ArticleGuideServiceImpl.java#L135`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L109-L130`）

### 5.3 边界条件与异常分支

- 缺少或无法解析 @RequestShId 租户上下文（NoAuthorityException） → 由全局异常处理器返回 HTTP 200，业务码 426（`xhy-info-service/src/main/java/com/info/controller/admin/AdminChamberGuideController.java#L79`）
- 请求参数 guide.getId() == null → 直接返回 ResponseUtil.badArgument()（HTTP 200，业务码 443）（`xhy-info-service/src/main/java/com/info/controller/admin/AdminChamberGuideController.java#L82-L84`）
- 目标文章不存在或所属 shId 与当前登录租户 shId 不一致 → 通过 AssertUtils.error 抛出 ValidateException("文章不存在或无操作权限")，业务码 447，事务回滚（`xhy-info-service/src/main/java/com/info/service/impl/ArticleGuideServiceImpl.java#L120-L122`）

### 5.4 静态不可判定 / 待核实项

- 若请求未传 categoryIds（为 null），Service 第 127 行直接调用 article.getCategoryIds().forEach(...) 是否存在前置校验或容错未在源码切片中体现。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_article` | 无条件 | `articleDao.findById(article.getId())` | `xhy-info-service/src/main/java/com/info/service/impl/ArticleGuideServiceImpl.java#L120` |
| `write` (DML) | `xhy_article` | 无条件 | `articleDao.updateById(article)` | `xhy-info-service/src/main/java/com/info/service/impl/ArticleGuideServiceImpl.java#L125` |
| `write` (DML) | `xhy_category` | 无条件 | `categoryDao.updateById(category)` | `xhy-info-service/src/main/java/com/info/service/impl/ArticleGuideServiceImpl.java#L132` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(existing == null \|\| !Objects.equals(existing.getShId(),article.getShId()),"文章不存在或无操作权限")` | `xhy-info-service/src/main/java/com/info/service/impl/ArticleGuideServiceImpl.java#L121` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-info-service/src/main/java/com/info/service/impl/ArticleGuideServiceImpl.java#L117`)
- **事件 / Redis / MQ 交互**：`batchDel` (`xhy-info-service/src/main/java/com/info/service/impl/ArticleGuideServiceImpl.java#L135`); `execute` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L112`); `scan` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L117`); `delete` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L125`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L128`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L128`)

**调用链源码切片索引**：

- `[L0 controller]` `com.info.controller.admin.AdminChamberGuideController#update(java.lang.Integer,com.info.entity.bo.XhyArticleBo)` → `xhy-info-service/src/main/java/com/info/controller/admin/AdminChamberGuideController.java#L77-L91`
- `[L1 service]` `com.info.service.impl.ArticleGuideServiceImpl#update(com.info.entity.bo.XhyArticleBo)` → `xhy-info-service/src/main/java/com/info/service/impl/ArticleGuideServiceImpl.java#L116-L138`
- `[L2 other]` `com.shy.common.util.RedisUtil#batchDel(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L106-L130`
