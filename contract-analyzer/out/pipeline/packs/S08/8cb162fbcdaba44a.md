# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::8cb162fbcdaba44a`
- routeId: `8cb162fbcdaba44a`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/admin/forum/reply/delete`
- resolvedPath: `/admin/forum/reply/delete`
- controller: `AdminForumReplyPostController`
- handlerSignature: `com.shy.admin.controller.AdminForumReplyPostController#deleteReply(java.lang.Long,com.shy.common.auth.entity.XhyPrincipal,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminForumReplyPostController.java`
- handlerSummary: 删除回帖
- handlerDoc: 删除回帖 @param id  回帖ID @param principal  用户ID @return 删除结果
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
| 3 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 4 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L313`、`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L318`、`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L112`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_forum_reply_post, xhy_user
- tablesWritten: xhy_forum_reply_post, xhy_forum_topic_post

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_forum_reply_post | operation=xhyForumReplyPostMapper.selectReplyById(id) | branch=L85 if (shId == null) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L86 | xmlEvidence=xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyForumReplyPostMapper.xml#L96-107
- #2 | kind=read | sqlOp=SELECT | table=xhy_user | operation=xhyForumReplyPostMapper.selectReplyById(id) | branch=L85 if (shId == null) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L86 | xmlEvidence=xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyForumReplyPostMapper.xml#L96-107
- #3 | kind=read | sqlOp=SELECT | table=xhy_forum_reply_post | operation=xhyForumReplyPostMapper.selectReplyByIdWithShId(id,shId) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L88 | xmlEvidence=xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyForumReplyPostMapper.xml#L109-122
- #4 | kind=read | sqlOp=SELECT | table=xhy_user | operation=xhyForumReplyPostMapper.selectReplyByIdWithShId(id,shId) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L88 | xmlEvidence=xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyForumReplyPostMapper.xml#L109-122
- #5 | kind=write | sqlOp=DML | table=xhy_forum_reply_post | operation=xhyForumReplyPostMapper.updateByExampleSelective(updatePost,example) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L244 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #6 | kind=write | sqlOp=UPDATE | table=xhy_forum_topic_post | operation=xhyForumTopicPostMapper.decrementCommentCount(replyPost.getTopicId()) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L247 | xmlEvidence=xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyForumTopicPostMapper.xml#L37-42
- #7 | kind=read | sqlOp=SELECT | table=xhy_forum_reply_post | operation=xhyForumReplyPostMapper.selectByPrimaryKey(id) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L109 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #8 | kind=read | sqlOp=SELECT | table=xhy_forum_reply_post | operation=xhyForumReplyPostMapper.selectByPrimaryKeyWithTenant(id,shId) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L110 | via=dao-method-heuristic

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L312 if (existingReply == null) | snippet=new BizException("回帖不存在") | ev=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L313
- #2 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L317 if (!Objects.equals(existingReply.getUserId(),principal.getUserId()) && principal.getIsAdmin() == 0) | snippet=new BizException("无权限操作此回帖") | ev=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L318
- #3 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L111 if (replyPost == null || Boolean.TRUE.equals(replyPost.getDeleted())) | snippet=new BizException("回帖不存在") | ev=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L112

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional | classFqn=com.shy.db.service.impl.ForumReplyPostServiceImpl | method=deleteReply(java.lang.Long,java.lang.Integer) | evidence=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L230

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_forum_reply_post ← operation=xhyForumReplyPostMapper.updateByExampleSelective(updatePost,example) callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L244
- 表 xhy_forum_topic_post ← operation=xhyForumTopicPostMapper.decrementCommentCount(replyPost.getTopicId()) callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L247

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 2 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 404, 426, 443, 445

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminForumReplyPostController sig=deleteReply(java.lang.Long,com.shy.common.auth.entity.XhyPrincipal,java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminForumReplyPostController.java#L141-L166 incomingBranch=None
```java
 141:     /**
 142:      * 删除回帖
 143:      *
 144:      * @param id 回帖ID
 145:      * @param principal 用户ID
 146:      * @return 删除结果
 147:      */
 148:     @Operation(summary = "删除回帖", description = "根据回帖ID删除回帖（软删除）")
 149:     @Parameter(name = "id", description = "回帖ID", required = true)
 150:     @Parameter(name = "userId", description = "用户ID", required = true)
 151:     @GetMapping("/delete")
 152:     public ApiResult<Void> deleteReply(
 153:             @RequestParam Long id,
 154:             @LoginInfo XhyPrincipal principal,
 155:             @RequestShId Integer shId) {
 156:         // 管理端删除回帖时按登录租户校验归属，避免跨租户删除
 157:         XhyForumReplyPost existingReply = forumReplyPostService.getReplyById(id, shId);
 158:         if (existingReply == null) {
 159:             return ApiResult.fail(404, "回帖不存在");
 160:         }
 161:         forumReplyPostService.checkDataAuth(principal, existingReply);
 162: 
 163: 
 164:         forumReplyPostService.deleteReply(id, shId);
 165:         return ApiResult.ok();
 166:     }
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

### [3] role=service depth=1 class=com.shy.db.service.impl.ForumReplyPostServiceImpl sig=checkDataAuth(com.shy.common.auth.entity.XhyPrincipal,com.shy.db.entity.XhyForumReplyPost) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L310-L320 incomingBranch=None
```java
 310:     @Override
 311:     public void checkDataAuth(XhyPrincipal principal, XhyForumReplyPost existingReply) {
 312:         if (existingReply == null) {
 313:             throw new BizException("回帖不存在");
 314:         }
 315: 
 316:         // 检查权限：只有创建者或管理员可以修改/删除
 317:         if (!Objects.equals(existingReply.getUserId(), principal.getUserId()) && principal.getIsAdmin()==0) {
 318:             throw new BizException("无权限操作此回帖");
 319:         }
 320:     }
```

### [4] role=service depth=1 class=com.shy.db.service.impl.ForumReplyPostServiceImpl sig=deleteReply(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L229-L248 incomingBranch=None
```java
 229:     @Override
 230:     @Transactional
 231:     public void deleteReply(Long id, Integer shId) {
 232:         XhyForumReplyPost replyPost = requireReply(id, shId);
 233:         // 软删除回帖
 234:         XhyForumReplyPost updatePost = new XhyForumReplyPost();
 235:         updatePost.setId(id);
 236:         updatePost.setDeleted(true);
 237:         updatePost.setUpdateTime(new Date());
 238: 
 239:         Example example = new Example(XhyForumReplyPost.class);
 240:         example.createCriteria()
 241:                 .andEqualTo("id", id)
 242:                 .andEqualTo("shId", replyPost.getShId())
 243:                 .andEqualTo("deleted", false);
 244:         xhyForumReplyPostMapper.updateByExampleSelective(updatePost, example);
 245: 
 246:         // 更新主题帖评论数
 247:         xhyForumTopicPostMapper.decrementCommentCount(replyPost.getTopicId());
 248:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.ForumReplyPostServiceImpl sig=requireReply(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L104-L115 incomingBranch=None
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
