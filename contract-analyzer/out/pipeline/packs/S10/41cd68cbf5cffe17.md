# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::41cd68cbf5cffe17`
- routeId: `41cd68cbf5cffe17`
- service: `xhy-api`
- complexity: `BRANCHED`
- methods: POST
- declaredPath: `/admin/vote/update`
- resolvedPath: `/admin/vote/update`
- controller: `AdminVoteController`
- handlerSignature: `com.shy.admin.controller.AdminVoteController#update(com.shy.db.entity.ZpVote)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminVoteController.java`
- handlerSummary: 编辑表决
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [tenant.body-sh-id-rewrite] 管理端请求体 TenantShIdBody.shId 登录租户覆盖；evidence: `xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L24-L28`、`xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L24-L86`、`xhy-common/src/main/java/com/shy/common/dto/TenantShIdBody.java#L10-L18`、`xhy-common/src/main/java/com/shy/common/annotation/KeepBodyShId.java#L15-L19`
  - [aop.idempotent] 并发防重幂等锁（@Idempotent）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L64`、`xhy-common/src/main/java/com/shy/common/annotation/Idempotent.java#L28-L48`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L137`、`xhy-common/src/main/java/com/shy/common/util/IdempotentKeyUtil.java#L35-L246`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| vote | body | com.shy.db.entity.ZpVote | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（4 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L133`、`xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L138`、`xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L148`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_vote_group, zp_vote
- tablesWritten: zp_vote

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=DML | table=zp_vote | operation=voteMapper.updateByPrimaryKeySelective(vote) | callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L198 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #2 | kind=read | sqlOp=SELECT | table=zp_vote | operation=voteMapper.selectByPrimaryKey(id) | branch=L190 if (shId != null) | callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L135 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #3 | kind=read | sqlOp=SELECT | table=zp_vote | operation=voteMapper.selectByPrimaryKeyWithTenant(id,shId) | branch=L190 if (shId != null) | callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L136 | via=dao-method-heuristic
- #4 | kind=read | sqlOp=SELECT | table=xhy_vote_group | operation=groupMapper.selectByPrimaryKey(id) | branch=L193 if (vote.getGroupId() != null) | callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L150 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #5 | kind=read | sqlOp=SELECT | table=xhy_vote_group | operation=groupMapper.selectByPrimaryKeyWithTenant(id,shId) | branch=L193 if (vote.getGroupId() != null) | callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L151 | via=dao-method-heuristic

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L132 if (id == null) | snippet=new ValidateException("表决不存在！") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L133
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L137 if (vote == null || Boolean.TRUE.equals(vote.getDeleted())) | snippet=new ValidateException("表决不存在！") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L138
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L147 if (id == null) | snippet=new ValidateException("表决分组不存在！") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L148
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L152 if (group == null || Boolean.TRUE.equals(group.getDeleted())) | snippet=new ValidateException("表决分组不存在！") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L153

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 zp_vote ← operation=voteMapper.updateByPrimaryKeySelective(vote) callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L198

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 4 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminVoteController sig=update(com.shy.db.entity.ZpVote) file=xhy-api/src/main/java/com/shy/admin/controller/AdminVoteController.java#L129-L136 incomingBranch=None
```java
 129:     @Operation(summary = "编辑表决")
 130:     @PostMapping("/update")
 131:     @Idempotent
 132:     public Object update(@RequestBody ZpVote vote) {
 133:         // shId 由 TenantBodyShIdAdvice 写入，服务层据此校验表决/分组归属
 134:         voteService.updateVote(vote, vote.getShId());
 135:         return ResponseUtil.ok();
 136:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.VoteServiceImpl sig=updateVote(com.shy.db.entity.ZpVote,java.lang.Integer) file=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L188-L199 incomingBranch=None
```java
 188:     @Override
 189:     public void updateVote(ZpVote vote, Integer shId) {
 190:         if (shId != null) {
 191:             requireVote(vote.getId(), shId);
 192:             // 表决所属分组也不能被改到其他租户，避免表决与分组跨租户错配
 193:             if (vote.getGroupId() != null) {
 194:                 requireGroup(vote.getGroupId(), shId);
 195:             }
 196:             vote.setShId(shId);
 197:         }
 198:         voteMapper.updateByPrimaryKeySelective(vote);
 199:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.VoteServiceImpl sig=requireVote(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L128-L141 incomingBranch=L190 if (shId != null)
```java
 128:     /**
 129:      * 管理端表决入口统一按 id + 登录租户取数，避免只凭主键改到别的协会数据。
 130:      */
 131:     private ZpVote requireVote(Long id, Integer shId) {
 132:         if (id == null) {
 133:             throw new ValidateException("表决不存在！");
 134:         }
 135:         ZpVote vote = shId == null ? voteMapper.selectByPrimaryKey(id)
 136:                 : voteMapper.selectByPrimaryKeyWithTenant(id, shId);
 137:         if (vote == null || Boolean.TRUE.equals(vote.getDeleted())) {
 138:             throw new ValidateException("表决不存在！");
 139:         }
 140:         return vote;
 141:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.VoteServiceImpl sig=requireGroup(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L143-L156 incomingBranch=L193 if (vote.getGroupId() != null)
```java
 143:     /**
 144:      * 分组入口同样按 id + 登录租户取数，兼容内部旧调用（shId 为空时保持原主键查询）。
 145:      */
 146:     private XhyVoteGroup requireGroup(Long id, Integer shId) {
 147:         if (id == null) {
 148:             throw new ValidateException("表决分组不存在！");
 149:         }
 150:         XhyVoteGroup group = shId == null ? groupMapper.selectByPrimaryKey(id)
 151:                 : groupMapper.selectByPrimaryKeyWithTenant(id, shId);
 152:         if (group == null || Boolean.TRUE.equals(group.getDeleted())) {
 153:             throw new ValidateException("表决分组不存在！");
 154:         }
 155:         return group;
 156:     }
```
