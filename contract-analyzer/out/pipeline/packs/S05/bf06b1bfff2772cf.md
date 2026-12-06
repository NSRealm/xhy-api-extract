# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::bf06b1bfff2772cf`
- routeId: `bf06b1bfff2772cf`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/${minaCp.name}/wx/forum/reply/list`
- resolvedPath: `/mina/wx/forum/reply/list`
- controller: `WxForumReplyPostController`
- handlerSignature: `com.shy.wx.controller.WxForumReplyPostController#getRepliesByTopicId(java.lang.Long,java.lang.Integer,java.lang.Long,int,int)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxForumReplyPostController.java`
- handlerSummary: 获取主题帖回帖列表
- handlerDoc: 获取主题帖下的回帖列表 @param topicId  主题帖ID @param shId  协会ID @return 回帖列表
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
| topicId | query | java.lang.Long | True |  |  |
| shId | query | java.lang.Integer | True |  |  |
| userId | context | java.lang.Long | False |  | auth.user |
| pageNum | query | int | False | 1 |  |
| pageSize | query | int | False | 10 |  |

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
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L99`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_forum_like, xhy_forum_reply_post, xhy_forum_topic_post, xhy_user
- tablesWritten: xhy_forum_topic_post

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_forum_reply_post | operation=xhyForumReplyPostMapper.selectReplyPostsWithLike(shId,topicId,userId) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L60 | xmlEvidence=xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyForumReplyPostMapper.xml#L47-69 | dynamicTags=if
- #2 | kind=read | sqlOp=SELECT | table=xhy_user | operation=xhyForumReplyPostMapper.selectReplyPostsWithLike(shId,topicId,userId) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L60 | xmlEvidence=xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyForumReplyPostMapper.xml#L47-69 | dynamicTags=if
- #3 | kind=read | sqlOp=SELECT | table=xhy_forum_like | operation=xhyForumReplyPostMapper.selectReplyPostsWithLike(shId,topicId,userId) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L60 | xmlEvidence=xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyForumReplyPostMapper.xml#L47-69 | dynamicTags=if
- #4 | kind=write | sqlOp=UPDATE | table=xhy_forum_topic_post | operation=xhyForumTopicPostMapper.incrementViewCount(topicId) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L62 | xmlEvidence=xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyForumTopicPostMapper.xml#L61-66
- #5 | kind=read | sqlOp=SELECT | table=xhy_forum_topic_post | operation=xhyForumTopicPostMapper.selectByPrimaryKey(topicId) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L96 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #6 | kind=read | sqlOp=SELECT | table=xhy_forum_topic_post | operation=xhyForumTopicPostMapper.selectByPrimaryKeyWithTenant(topicId,shId) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L97 | via=dao-method-heuristic

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L98 if (topicPost == null || Boolean.TRUE.equals(topicPost.getDeleted())) | snippet=new BizException("主题帖不存在") | ev=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L99

### transactions（事务边界）
- tx#1 annotation=DataSource | src=@DataSource(DataSourceType.WRITE) | classFqn=com.shy.db.service.impl.ForumReplyPostServiceImpl | method=getRepliesByTopicId(java.lang.Long,java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer) | evidence=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L53

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_forum_topic_post ← operation=xhyForumTopicPostMapper.incrementViewCount(topicId) callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L62

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 0 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxForumReplyPostController sig=getRepliesByTopicId(java.lang.Long,java.lang.Integer,java.lang.Long,int,int) file=xhy-api/src/main/java/com/shy/wx/controller/WxForumReplyPostController.java#L42-L63 incomingBranch=None
```java
  42:     /**
  43:      * 获取主题帖下的回帖列表
  44:      *
  45:      * @param topicId 主题帖ID
  46:      * @param shId 协会ID
  47:      * @return 回帖列表
  48:      */
  49:     @Operation(summary = "获取主题帖回帖列表", description = "获取指定主题帖下的所有回帖")
  50:     @Parameter(name = "topicId", description = "主题帖ID", required = true)
  51:     @Parameter(name = "shId", description = "协会ID", required = true)
  52:     @Parameter(name = "userId", description = "用户ID")
  53:     @Parameter(name = "pageNum", description = "页码，默认1")
  54:     @Parameter(name = "pageSize", description = "每页大小，默认10")
  55:     @GetMapping("/list")
  56:     public ApiResult<PageInfo<XhyForumReplyPostDto>> getRepliesByTopicId(
  57:             @RequestParam Long topicId,
  58:             @RequestParam Integer shId,
  59:             @RequestUser(value = false) Long userId,
  60:             @RequestParam(defaultValue = "1") int pageNum,
  61:             @RequestParam(defaultValue = "10") int pageSize) {
  62:         return ApiResult.ok(forumReplyPostService.getRepliesByTopicId(topicId, shId, userId, pageNum, pageSize));
  63:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ForumReplyPostServiceImpl sig=getRepliesByTopicId(java.lang.Long,java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L53-L64 incomingBranch=None
```java
  53:     @DataSource(DataSourceType.WRITE)
  54:     @Override
  55:     public PageInfo<XhyForumReplyPostDto> getRepliesByTopicId(Long topicId, Integer shId, Long userId, Integer pageNum, Integer pageSize) {
  56:         // 先确认主题帖属于当前租户，避免仅凭 topicId 触发别家主题帖的浏览量自增
  57:         requireTopic(topicId, shId);
  58:         //获取回帖列表
  59:         PageHelper.startPage(pageNum, pageSize);
  60:         List<XhyForumReplyPostDto> forumReplyPostDtos = xhyForumReplyPostMapper.selectReplyPostsWithLike(shId, topicId, userId);
  61:         //增加浏览量计数
  62:         xhyForumTopicPostMapper.incrementViewCount(topicId);
  63:         return new PageInfo<>(forumReplyPostDtos);
  64:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ForumReplyPostServiceImpl sig=requireTopic(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L91-L102 incomingBranch=None
```java
  91:     /**
  92:      * 管理端按 id + 登录租户校验主题帖，返回实体供后续逻辑复用
  93:      */
  94:     private XhyForumTopicPost requireTopic(Long topicId, Integer shId) {
  95:         XhyForumTopicPost topicPost = shId == null
  96:                 ? xhyForumTopicPostMapper.selectByPrimaryKey(topicId)
  97:                 : xhyForumTopicPostMapper.selectByPrimaryKeyWithTenant(topicId, shId);
  98:         if (topicPost == null || Boolean.TRUE.equals(topicPost.getDeleted())) {
  99:             throw new BizException("主题帖不存在");
 100:         }
 101:         return topicPost;
 102:     }
```
