# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::dd30259aa3ecdc8a`
- routeId: `dd30259aa3ecdc8a`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/admin/forum/reply/top`
- resolvedPath: `/admin/forum/reply/top`
- controller: `AdminForumReplyPostController`
- handlerSignature: `com.shy.admin.controller.AdminForumReplyPostController#topReply(java.lang.Long,com.shy.common.auth.entity.XhyPrincipal,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminForumReplyPostController.java`
- handlerSummary: 置顶回帖
- handlerDoc: 置顶回帖 @param id  回帖ID @param principal  用户ID @param shId  协会ID @return 置顶结果
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.login-info] @LoginInfo 完整登录主体 XhyPrincipal 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L21`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/LoginInfoResolver.java#L30-L57`、`xhy-common/src/main/java/com/shy/common/annotation/LoginInfo.java#L14-L18`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| id | query | java.lang.Long | True |  |  |
| principal | context | com.shy.common.auth.entity.XhyPrincipal | False |  | auth.loginInfo |
| shId | context | java.lang.Integer | False |  | tenant.shId |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | return | 200 | 404 | json | application/json |  |
| 3 | return | 200 | -1 | json | application/json |  |
| 4 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 5 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 6 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[6].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumTopicPostServiceImpl.java#L180`、`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumTopicPostServiceImpl.java#L185`、`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L112`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_forum_reply_post, xhy_forum_topic_post, xhy_user
- tablesWritten: xhy_forum_reply_post

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_forum_reply_post | operation=xhyForumReplyPostMapper.selectReplyById(id) | branch=L85 if (shId == null) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L86 | xmlEvidence=xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyForumReplyPostMapper.xml#L96-107
- #2 | kind=read | sqlOp=SELECT | table=xhy_user | operation=xhyForumReplyPostMapper.selectReplyById(id) | branch=L85 if (shId == null) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L86 | xmlEvidence=xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyForumReplyPostMapper.xml#L96-107
- #3 | kind=read | sqlOp=SELECT | table=xhy_forum_reply_post | operation=xhyForumReplyPostMapper.selectReplyByIdWithShId(id,shId) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L88 | xmlEvidence=xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyForumReplyPostMapper.xml#L109-122
- #4 | kind=read | sqlOp=SELECT | table=xhy_user | operation=xhyForumReplyPostMapper.selectReplyByIdWithShId(id,shId) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L88 | xmlEvidence=xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyForumReplyPostMapper.xml#L109-122
- #5 | kind=read | sqlOp=SELECT | table=xhy_forum_topic_post | operation=xhyForumTopicPostMapper.selectTopicPostById(id) | branch=L51 if (shId == null) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumTopicPostServiceImpl.java#L52 | xmlEvidence=xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyForumTopicPostMapper.xml#L86-92
- #6 | kind=read | sqlOp=SELECT | table=xhy_user | operation=xhyForumTopicPostMapper.selectTopicPostById(id) | branch=L51 if (shId == null) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumTopicPostServiceImpl.java#L52 | xmlEvidence=xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyForumTopicPostMapper.xml#L86-92
- #7 | kind=read | sqlOp=SELECT | table=xhy_forum_topic_post | operation=xhyForumTopicPostMapper.selectTopicPostByIdWithShId(id,shId) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumTopicPostServiceImpl.java#L54 | xmlEvidence=xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyForumTopicPostMapper.xml#L94-101
- #8 | kind=read | sqlOp=SELECT | table=xhy_user | operation=xhyForumTopicPostMapper.selectTopicPostByIdWithShId(id,shId) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumTopicPostServiceImpl.java#L54 | xmlEvidence=xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyForumTopicPostMapper.xml#L94-101
- #9 | kind=write | sqlOp=DML | table=xhy_forum_reply_post | operation=xhyForumReplyPostMapper.updateByPrimaryKeySelective(replyPost) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L292 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #10 | kind=read | sqlOp=SELECT | table=xhy_forum_reply_post | operation=xhyForumReplyPostMapper.selectByPrimaryKey(id) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L109 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #11 | kind=read | sqlOp=SELECT | table=xhy_forum_reply_post | operation=xhyForumReplyPostMapper.selectByPrimaryKeyWithTenant(id,shId) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L110 | via=dao-method-heuristic

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L179 if (topicPost == null) | snippet=new BizException("主题帖不存在") | ev=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumTopicPostServiceImpl.java#L180
- #2 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L184 if (!Objects.equals(topicPost.getUserId(),principal.getUserId()) && principal.getIsAdmin() == 0) | snippet=new BizException("无权限操作此主题帖") | ev=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumTopicPostServiceImpl.java#L185
- #3 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L111 if (replyPost == null || Boolean.TRUE.equals(replyPost.getDeleted())) | snippet=new BizException("回帖不存在") | ev=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L112

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_forum_reply_post ← operation=xhyForumReplyPostMapper.updateByPrimaryKeySelective(replyPost) callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L292

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 4 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- -1, 0, 404, 426, 443, 445

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminForumReplyPostController sig=topReply(java.lang.Long,com.shy.common.auth.entity.XhyPrincipal,java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminForumReplyPostController.java#L208-L240 incomingBranch=None
```java
 208:     /**
 209:      * 置顶回帖
 210:      *
 211:      * @param id 回帖ID
 212:      * @param principal 用户ID
 213:      * @param shId 协会ID
 214:      * @return 置顶结果
 215:      */
 216:     @Operation(summary = "置顶回帖", description = "将指定回帖置顶")
 217:     @Parameter(name = "id", description = "回帖ID", required = true)
 218:     @Parameter(name = "userId", description = "用户ID", required = true)
 219:     @Parameter(name = "shId", description = "协会ID", required = true)
 220:     @GetMapping("/top")
 221:     public ApiResult<XhyForumReplyPost> topReply(
 222:             @RequestParam Long id,
 223:             @LoginInfo XhyPrincipal principal,
 224:             @RequestShId Integer shId) {
 225:         // 获取回帖信息时按登录租户校验归属
 226:         XhyForumReplyPost existingReply = forumReplyPostService.getReplyById(id, shId);
 227:         if (existingReply == null) {
 228:             return ApiResult.fail(404, "回帖不存在");
 229:         }
 230: 
 231:         // 获取主题帖信息时同样按登录租户校验
 232:         XhyForumTopicPost topicPost = forumTopicPostService.getTopicPostById(existingReply.getTopicId(), shId);
 233:         forumTopicPostService.checkDataAuth(principal, topicPost);
 234: 
 235:         try {
 236:             return ApiResult.ok(forumReplyPostService.topReply(id, shId));
 237:         } catch (Exception e) {
 238:             return ApiResult.fail(-1, e.getMessage());
 239:         }
 240:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ForumReplyPostServiceImpl sig=getReplyById(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L83-L89 incomingBranch=None
```java
  83:     @Override
  84:     public XhyForumReplyPostDto getReplyById(Long id, Integer shId) {
  85:         if (shId == null) {
  86:             return xhyForumReplyPostMapper.selectReplyById(id);
  87:         }
  88:         return xhyForumReplyPostMapper.selectReplyByIdWithShId(id, shId);
  89:     }
```

### [3] role=service depth=1 class=com.shy.db.service.impl.ForumTopicPostServiceImpl sig=getTopicPostById(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumTopicPostServiceImpl.java#L49-L55 incomingBranch=None
```java
  49:     @Override
  50:     public XhyForumTopicPostDto getTopicPostById(Long id, Integer shId) {
  51:         if (shId == null) {
  52:             return xhyForumTopicPostMapper.selectTopicPostById(id);
  53:         }
  54:         return xhyForumTopicPostMapper.selectTopicPostByIdWithShId(id, shId);
  55:     }
```

### [4] role=service depth=1 class=com.shy.db.service.impl.ForumTopicPostServiceImpl sig=checkDataAuth(com.shy.common.auth.entity.XhyPrincipal,com.shy.db.entity.XhyForumTopicPost) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumTopicPostServiceImpl.java#L177-L187 incomingBranch=None
```java
 177:     @Override
 178:     public void checkDataAuth(XhyPrincipal principal, XhyForumTopicPost topicPost) {
 179:         if (topicPost == null) {
 180:             throw new BizException("主题帖不存在");
 181:         }
 182: 
 183:         // 检查权限：只有主题帖创建者或管理员可以操作
 184:         if (!Objects.equals(topicPost.getUserId(), principal.getUserId()) && principal.getIsAdmin() == 0) {
 185:             throw new BizException("无权限操作此主题帖");
 186:         }
 187:     }
```

### [5] role=service depth=1 class=com.shy.db.service.impl.ForumReplyPostServiceImpl sig=topReply(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L284-L295 incomingBranch=None
```java
 284:     @Override
 285:     public XhyForumReplyPost topReply(Long id, Integer shId) {
 286:         // 检查回帖是否存在且属于当前租户
 287:         XhyForumReplyPost replyPost = requireReply(id, shId);
 288: 
 289:         // 更新置顶状态
 290:         replyPost.setIsTop(true);
 291:         replyPost.setUpdateTime(new Date());
 292:         xhyForumReplyPostMapper.updateByPrimaryKeySelective(replyPost);
 293: 
 294:         return replyPost;
 295:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.ForumReplyPostServiceImpl sig=requireReply(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L104-L115 incomingBranch=None
```java
 104:     /**
 105:      * 管理端按 id + 登录租户校验回帖，返回实体供后续逻辑复用
 106:      */
 107:     private XhyForumReplyPost requireReply(Long id, Integer shId) {
 108:         XhyForumReplyPost replyPost = shId == null
 109:                 ? xhyForumReplyPostMapper.selectByPrimaryKey(id)
 110:                 : xhyForumReplyPostMapper.selectByPrimaryKeyWithTenant(id, shId);
 111:         if (replyPost == null || Boolean.TRUE.equals(replyPost.getDeleted())) {
 112:             throw new BizException("回帖不存在");
 113:         }
 114:         return replyPost;
 115:     }
```
