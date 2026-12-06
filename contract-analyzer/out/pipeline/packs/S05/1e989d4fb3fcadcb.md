# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::1e989d4fb3fcadcb`
- routeId: `1e989d4fb3fcadcb`
- service: `xhy-api`
- complexity: `SIMPLE_CRUD`
- methods: GET
- declaredPath: `/${minaCp.name}/wx/forum/topic/list`
- resolvedPath: `/mina/wx/forum/topic/list`
- controller: `WxForumTopicPostController`
- handlerSignature: `com.shy.wx.controller.WxForumTopicPostController#getTopicPostsByCategory(java.lang.Long,java.lang.Integer,int,int,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxForumTopicPostController.java`
- handlerSummary: 根据板块获取主题帖
- handlerDoc: 根据板块ID获取主题帖列表（分页） @param categoryId  板块ID @param shId  协会ID @param pageNum  页码，默认1 @param pageSize  每页大小，默认10 @return 分页主题帖列表
- authLevel: `mina_bearer_or_legacy`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.mina-anonymous] 会员端 /mina/** 匿名准入；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.request-user] @RequestUser 当前登录用户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L20`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestUserResolver.java#L31-L70`、`xhy-common/src/main/java/com/shy/common/annotation/RequestUser.java#L14-L23`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| categoryId | query | java.lang.Long | False |  |  |
| shId | query | java.lang.Integer | True |  |  |
| pageNum | query | int | False | 1 |  |
| pageSize | query | int | False | 10 |  |
| userId | context | java.lang.Long | False |  | auth.user |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_forum_like, xhy_forum_topic_post, xhy_user
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_forum_topic_post | operation=xhyForumTopicPostMapper.selectTopicPostsWithLike(shId,categoryId,userId) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumTopicPostServiceImpl.java#L40 | xmlEvidence=xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyForumTopicPostMapper.xml#L68-84 | dynamicTags=if
- #2 | kind=read | sqlOp=SELECT | table=xhy_user | operation=xhyForumTopicPostMapper.selectTopicPostsWithLike(shId,categoryId,userId) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumTopicPostServiceImpl.java#L40 | xmlEvidence=xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyForumTopicPostMapper.xml#L68-84 | dynamicTags=if
- #3 | kind=read | sqlOp=SELECT | table=xhy_forum_like | operation=xhyForumTopicPostMapper.selectTopicPostsWithLike(shId,categoryId,userId) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumTopicPostServiceImpl.java#L40 | xmlEvidence=xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyForumTopicPostMapper.xml#L68-84 | dynamicTags=if

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
（无业务异常）

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- （tablesWritten 为空，无需 db_write 条目）

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 0 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxForumTopicPostController sig=getTopicPostsByCategory(java.lang.Long,java.lang.Integer,int,int,java.lang.Long) file=xhy-api/src/main/java/com/shy/wx/controller/WxForumTopicPostController.java#L35-L58 incomingBranch=None
```java
  35:     /**
  36:      * 根据板块ID获取主题帖列表（分页）
  37:      *
  38:      * @param categoryId 板块ID
  39:      * @param shId 协会ID
  40:      * @param pageNum 页码，默认1
  41:      * @param pageSize 每页大小，默认10
  42:      * @return 分页主题帖列表
  43:      */
  44:     @Operation(summary = "根据板块获取主题帖", description = "分页获取指定板块下的主题帖列表")
  45:     @Parameter(name = "categoryId", description = "板块ID")
  46:     @Parameter(name = "shId", description = "协会ID")
  47:     @Parameter(name = "pageNum", description = "页码，默认1")
  48:     @Parameter(name = "pageSize", description = "每页大小，默认10")
  49:     @Parameter(name = "userId", description = "用户ID")
  50:     @GetMapping("/list")
  51:     public ApiResult<PageInfo<XhyForumTopicPostDto>> getTopicPostsByCategory(
  52:             @RequestParam(required = false) Long categoryId,
  53:             @RequestParam Integer shId,
  54:             @RequestParam(defaultValue = "1") int pageNum,
  55:             @RequestParam(defaultValue = "10") int pageSize,
  56:             @RequestUser(value = false) Long userId) {
  57:         return ApiResult.ok(forumTopicPostService.getTopicPostsByCategory(categoryId, shId, pageNum, pageSize, userId));
  58:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ForumTopicPostServiceImpl sig=getTopicPostsByCategory(java.lang.Long,java.lang.Integer,int,int,java.lang.Long) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumTopicPostServiceImpl.java#L37-L42 incomingBranch=None
```java
  37:     @Override
  38:     public PageInfo<XhyForumTopicPostDto> getTopicPostsByCategory(Long categoryId, Integer shId, int pageNum, int pageSize, Long userId) {
  39:         PageHelper.startPage(pageNum, pageSize);
  40:         List<XhyForumTopicPostDto> forumTopicPosts = xhyForumTopicPostMapper.selectTopicPostsWithLike(shId, categoryId, userId);
  41:         return new PageInfo<>(forumTopicPosts);
  42:     }
```
