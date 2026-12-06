# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::3a7dbdfad181dccd`
- routeId: `3a7dbdfad181dccd`
- service: `xhy-api`
- complexity: `BRANCHED`
- methods: POST
- declaredPath: `/minaAdmin/comment/onShow`
- resolvedPath: `/minaAdmin/comment/onShow`
- controller: `MinaCommentController`
- handlerSignature: `com.shy.minaAdmin.controller.MinaCommentController#onShow(java.lang.Long,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaCommentController.java`
- handlerSummary: 
- handlerDoc: 显示评论 @param id      评论id @param onShow  小程序端是否展示
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [ratelimit.global-ip-uri] 全局 IP+URI 频控与官网关闭开关过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L45-L48`、`xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L33-L179`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L66`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L181`
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| id | queryOrForm | java.lang.Long | True |  |  |
| onShow | queryOrForm | java.lang.Integer | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（1 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CommentServiceImpl.java#L228`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: zp_comment
- tablesWritten: zp_comment

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_comment | operation=commentMapper.selectByPrimaryKey(id) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CommentServiceImpl.java#L226 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=write | sqlOp=DML | table=zp_comment | operation=commentMapper.updateByPrimaryKeySelective(comment) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CommentServiceImpl.java#L232 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L227 if (comment == null || (shId != null && !Objects.equals(comment.getShId(),shId))) | snippet=new ValidateException("未找到评论信息！") | ev=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CommentServiceImpl.java#L228

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=org.springframework.context.ApplicationEventPublisher | method=publishEvent | snippet=applicationContext.publishEvent(new CommentAdviseEvent(comment.getShId(),comment.getSubjectId().intValue(),comment.getId(),comment.getUserId... | branch=L234 if (onShow == 1) | evidence=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CommentServiceImpl.java#L237
- ev#2 owner=org.springframework.context.ApplicationEventPublisher | method=publishEvent | snippet=applicationContext.publishEvent(new CommentAdviseEvent(comment.getShId(),comment.getSubjectId().intValue(),comment.getId(),comment.getUserId... | branch=L234 else !(onShow == 1) | evidence=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CommentServiceImpl.java#L241

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 zp_comment ← operation=commentMapper.updateByPrimaryKeySelective(comment) callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CommentServiceImpl.java#L232

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 0 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.minaAdmin.controller.MinaCommentController sig=onShow(java.lang.Long,java.lang.Integer) file=xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaCommentController.java#L19-L29 incomingBranch=None
```java
  19:     /**
  20:      * 显示评论
  21:      *
  22:      * @param id     评论id
  23:      * @param onShow 小程序端是否展示
  24:      */
  25:     @PostMapping("onShow")
  26:     public Object onShow(@RequestParam Long id, @RequestParam Integer onShow) {
  27:         commentService.onShow(id, onShow);
  28:         return ResponseUtil.ok();
  29:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.CommentServiceImpl sig=onShow(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CommentServiceImpl.java#L219-L222 incomingBranch=None
```java
 219:     @Override
 220:     public void onShow(Long id, Integer onShow) {
 221:         onShow(id, onShow, null);
 222:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.CommentServiceImpl sig=onShow(java.lang.Long,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CommentServiceImpl.java#L224-L245 incomingBranch=None
```java
 224:     @Override
 225:     public void onShow(Long id, Integer onShow, Integer shId) {
 226:         ZpComment comment = commentMapper.selectByPrimaryKey(id);
 227:         if (comment == null || (shId != null && !Objects.equals(comment.getShId(), shId))) {
 228:             throw new ValidateException("未找到评论信息！");
 229:         }
 230:         comment.setOnShow(onShow);
 231:         comment.setUpdateTime(new Date());
 232:         commentMapper.updateByPrimaryKeySelective(comment);
 233:         if (comment.getType() == 1) {
 234:             if (onShow == 1) {
 235:                 // 评论转弹幕
 236:                 comment.setAdviseTime(new Date());
 237:                 applicationContext.publishEvent(new CommentAdviseEvent(comment.getShId(),
 238:                         comment.getSubjectId().intValue(), comment.getId(), comment.getUserId(), Operate.REPLY));
 239:             } else {
 240:                 // 删除弹幕
 241:                 applicationContext.publishEvent(new CommentAdviseEvent(comment.getShId(),
 242:                         comment.getSubjectId().intValue(), comment.getId(), comment.getUserId(), Operate.DELETE));
 243:             }
 244:         }
 245:     }
```
