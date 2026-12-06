# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::8faffc1b0da2dfd5`
- routeId: `8faffc1b0da2dfd5`
- service: `xhy-api`
- complexity: `BRANCHED`
- methods: GET
- declaredPath: `/server/interactive/getStatisticsByArticleId`
- resolvedPath: `/server/interactive/getStatisticsByArticleId`
- controller: `interactiveServer`
- handlerSignature: `com.shy.server.interactiveServer#getStatisticsByArticleId(java.lang.Integer,java.lang.Long,java.lang.String,java.lang.Long,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/server/interactiveServer.java`
- handlerSummary: 
- authLevel: `public_ignore_path`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
- keyCrosscutting:
  - [auth.ignore-path] 安全链白名单（完全跳过认证与主体校验）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | query | java.lang.Integer | True |  |  |
| articleId | query | java.lang.Long | True |  |  |
| openId | query | java.lang.String | True |  |  |
| userId | query | java.lang.Long | False |  |  |
| type | query | java.lang.Integer | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 |  | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
证据：
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: zp_article_interactive, zp_comment
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_article_interactive | operation=articleInteractiveMapper.getArticleInteractiveData(shId,articleId,type) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L55 | xmlEvidence=xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/ZpArticleInteractiveMapper.xml#L37-50
- #2 | kind=read | sqlOp=SELECT | table=zp_article_interactive | operation=articleInteractiveMapper.selectByExampleLimitOne(example) | branch=L65 if (userId == null || userId == 0) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L84 | via=dao-method-heuristic
- #3 | kind=read | sqlOp=SELECT | table=zp_article_interactive | operation=articleInteractiveMapper.selectByExampleLimitOne(example) | branch=L65 else !(userId == null || userId == 0) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L150 | via=dao-method-heuristic
- #4 | kind=read | sqlOp=SELECT | table=zp_comment | operation=commentMapper.selectCountByExample(example) | branch=L72 if (type == 2 || type == 6) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CommentServiceImpl.java#L178 | via=SelectCountByExampleMapper.selectCountByExample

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
- 本接口共 3 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 443, 445

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.server.interactiveServer sig=getStatisticsByArticleId(java.lang.Integer,java.lang.Long,java.lang.String,java.lang.Long,java.lang.Integer) file=xhy-api/src/main/java/com/shy/server/interactiveServer.java#L41-L45 incomingBranch=None
```java
  41:     @GetMapping("getStatisticsByArticleId")
  42:     Map<String, Object> getStatisticsByArticleId(@RequestParam Integer shId, @RequestParam Long articleId, @RequestParam String openId,
  43:                                                  @RequestParam(required = false) Long userId, @RequestParam Integer type){
  44:         return articleInteractiveService.getStatisticsByArticleId(shId, articleId, openId, type, userId);
  45:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ArticleInteractiveServiceImpl sig=getStatisticsByArticleId(java.lang.Integer,java.lang.Long,java.lang.String,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L53-L78 incomingBranch=None
```java
  53:     @Override
  54:     public Map<String, Object> getStatisticsByArticleId(Integer shId, Long articleId, String openId, Integer type,Long userId) {
  55:         ArticleInteractiveData data = articleInteractiveMapper.getArticleInteractiveData(shId, articleId, type);
  56: 
  57:         Map<String, Object> map = new HashMap<>();
  58:         map.put("collects", data.getCollects());
  59:         map.put("likes", data.getLikes());
  60:         map.put("likeDisplay", data.getLikes());
  61:         map.put("views", data.getViews());
  62:         map.put("viewDisplay", data.getViews());
  63:         map.put("forwards", data.getForwards());
  64:         ZpArticleInteractive myInteractive;
  65:         if (userId == null || userId == 0) {
  66:             myInteractive = openId == null ? null : getInteractiveByOpenId(shId, articleId, openId, type);
  67:         } else {
  68:             myInteractive = getInteractiveByUserId(shId, articleId, userId, type);
  69:         }
  70:         map.put("myInteractive", myInteractive);
  71: 
  72:         if (type == 2 || type == 6) {
  73:             int commentCount = commentService.getCountBySubjectId(articleId, type == 2 ? 3 : 6);
  74:             map.put("commentCount", commentCount);
  75:         }
  76: 
  77:         return map;
  78:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ArticleInteractiveServiceImpl sig=getInteractiveByOpenId(java.lang.Integer,java.lang.Long,java.lang.String,java.lang.Integer) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L80-L85 incomingBranch=L65 if (userId == null || userId == 0)
```java
  80:     private ZpArticleInteractive getInteractiveByOpenId(Integer shId, Long articleId, String openId, Integer type) {
  81:         ZPExample example = new ZPExample(ZpArticleInteractive.class);
  82:         example.or().andEqualTo("shId", shId).andEqualTo("articleId", articleId).andEqualTo("deleted", 0)
  83:                 .andEqualTo("type", type).andEqualTo("openId", openId);
  84:         return articleInteractiveMapper.selectByExampleLimitOne(example);
  85:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.ArticleInteractiveServiceImpl sig=getInteractiveByUserId(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L145-L151 incomingBranch=L65 else !(userId == null || userId == 0)
```java
 145:     @Override
 146:     public ZpArticleInteractive getInteractiveByUserId(Integer shId, Long articleId, Long userId, Integer type) {
 147:         ZPExample example = new ZPExample(ZpArticleInteractive.class);
 148:         example.or().andEqualTo("shId", shId).andEqualTo("articleId", articleId).andEqualTo("deleted", 0)
 149:                 .andEqualTo("type", type).andEqualTo("userId", userId);
 150:         return articleInteractiveMapper.selectByExampleLimitOne(example);
 151:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.CommentServiceImpl sig=getCountBySubjectId(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CommentServiceImpl.java#L173-L179 incomingBranch=L72 if (type == 2 || type == 6)
```java
 173:     @Override
 174:     public int getCountBySubjectId(Long articleId, Integer type) {
 175:         ZPExample example = new ZPExample(ZpComment.class);
 176:         example.or().andEqualTo("subjectId", articleId).andEqualTo("type", type)
 177:                 .andEqualTo("deleted", 0).andEqualTo("onShow", 1);
 178:         return commentMapper.selectCountByExample(example);
 179:     }
```
