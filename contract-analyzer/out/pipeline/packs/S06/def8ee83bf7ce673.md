# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::def8ee83bf7ce673`
- routeId: `def8ee83bf7ce673`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/${minaCp.name}/wx/vote/activityVotes`
- resolvedPath: `/mina/wx/vote/activityVotes`
- controller: `WxVoteController`
- handlerSignature: `com.shy.wx.controller.WxVoteController#activityVotes(java.lang.Integer,java.lang.Integer,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxVoteController.java`
- handlerSummary: 表决详情
- authLevel: `mina_bearer_or_legacy`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.mina-anonymous] 会员端 /mina/** 匿名准入；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| activityId | query | java.lang.Integer | True |  |  |
| shId | query | java.lang.Integer | True |  |  |
| userId | query | java.lang.Long | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 456 | json | application/json |  |
| 2 | return | 200 | 0 | json | application/json |  |
| 3 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 4 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
证据：
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_activity, xhy_vote_group, zp_login, zp_vote, zp_vote_user
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_activity | operation=voteMapper.getVoteListWithVoteInfo(shId,activityId,userId) | callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L1706 | xmlEvidence=xhy-biz/xhy-biz-election/src/main/resources/com/shy/db/dao/ZpVoteMapper.xml#L89-114
- #2 | kind=read | sqlOp=SELECT | table=zp_vote | operation=voteMapper.getVoteListWithVoteInfo(shId,activityId,userId) | callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L1706 | xmlEvidence=xhy-biz/xhy-biz-election/src/main/resources/com/shy/db/dao/ZpVoteMapper.xml#L89-114
- #3 | kind=read | sqlOp=SELECT | table=xhy_vote_group | operation=voteMapper.getVoteListWithVoteInfo(shId,activityId,userId) | callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L1706 | xmlEvidence=xhy-biz/xhy-biz-election/src/main/resources/com/shy/db/dao/ZpVoteMapper.xml#L89-114
- #4 | kind=read | sqlOp=SELECT | table=zp_vote_user | operation=voteMapper.getVoteListWithVoteInfo(shId,activityId,userId) | callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L1706 | xmlEvidence=xhy-biz/xhy-biz-election/src/main/resources/com/shy/db/dao/ZpVoteMapper.xml#L89-114
- #5 | kind=read | sqlOp=SELECT | table=zp_login | operation=loginMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L42 | via=dao-method-heuristic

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
- 0, 443, 445, 456

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxVoteController sig=activityVotes(java.lang.Integer,java.lang.Integer,java.lang.Long) file=xhy-api/src/main/java/com/shy/wx/controller/WxVoteController.java#L53-L62 incomingBranch=None
```java
  53:     @Operation(summary = "表决详情")
  54:     @GetMapping("activityVotes")
  55:     @ApiDeprecated(version = "3.2.3")
  56:     public Object activityVotes(@RequestParam Integer activityId, @RequestParam Integer shId, @RequestParam Long userId) {
  57:         ZpLogin login = loginService.getByUserId(userId);
  58:         if (login == null || login.getUserId() == 0) {
  59:             return ResponseUtil.fail(456, "请先登录！");
  60:         }
  61:         return ResponseUtil.ok(voteService.getVoteListWithVoteInfo(shId, activityId, userId));
  62:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.LoginServiceImpl sig=getByUserId(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginServiceImpl.java#L344-L347 incomingBranch=None
```java
 344:     @Override
 345:     public ZpLogin getByUserId(Long userId) {
 346:         return loginQuerySupport.getByUserId(userId);
 347:     }
```

### [3] role=service depth=1 class=com.shy.db.service.impl.VoteServiceImpl sig=getVoteListWithVoteInfo(java.lang.Integer,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L1704-L1707 incomingBranch=None
```java
1704:     @Override
1705:     public List<ZpVote> getVoteListWithVoteInfo(Integer shId, Integer activityId, Long userId) {
1706:         return voteMapper.getVoteListWithVoteInfo(shId, activityId, userId);
1707:     }
```

### [4] role=component depth=2 class=com.shy.db.service.support.LoginQuerySupport sig=getByUserId(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L33-L43 incomingBranch=None
```java
  33:     /**
  34:      * 按用户 id 取登录记录（未删除），与原 LoginService#getByUserId 等价
  35:      */
  36:     public ZpLogin getByUserId(Long userId) {
  37:         if (userId == null || userId == 0) {
  38:             return null;
  39:         }
  40:         ZPExample example = new ZPExample(ZpLogin.class);
  41:         example.or().andEqualTo("userId", userId).andEqualTo("deleted", 0);
  42:         return loginMapper.selectByExampleLimitOne(example);
  43:     }
```
