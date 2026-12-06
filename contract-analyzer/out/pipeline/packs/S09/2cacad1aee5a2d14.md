# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::2cacad1aee5a2d14`
- routeId: `2cacad1aee5a2d14`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/member_guide/update`
- resolvedPath: `/admin/member_guide/update`
- controller: `AdminMemberGuideController`
- handlerSignature: `com.shy.admin.controller.AdminMemberGuideController#update(java.lang.Integer,com.shy.db.entity.TkMemberGuide)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberGuideController.java`
- handlerSummary: 修改会员风采
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | context | java.lang.Integer | False |  | tenant.shId |
| guide | modelAttribute | com.shy.db.entity.TkMemberGuide | False |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 443 | json | application/json |  |
| 2 | return | 200 | 0 | json | application/json |  |
| 3 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（1 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L217`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L217`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: zp_member_guide
- tablesWritten: zp_member_guide

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_member_guide | operation=memberGuideMapper.selectByPrimaryKeyWithTenant(guide.getId(),shId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L215 | via=dao-method-heuristic
- #2 | kind=write | sqlOp=DML | table=zp_member_guide | operation=memberGuideMapper.updateByPrimaryKeySelective(guide) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L207 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L216 if (memberGuide == null) | snippet=new ValidateException("会员风采不存在！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L217

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.MemberGuideServiceImpl | method=update(com.shy.db.entity.TkMemberGuide,java.lang.Integer) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L212
- tx#2 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.MemberGuideServiceImpl | method=update(com.shy.db.entity.TkMemberGuide) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L205

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=batchDel | snippet=redisUtil.batchDel(Constants.PC_MEMBER_GUIDE + guide.getShId()) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L208
- ev#2 owner=org.springframework.data.redis.core.RedisTemplate | method=execute | snippet=redisTemplate.execute((RedisCallback<Void>)connection -> { ScanOptions options=ScanOptions.scanOptions().match(prefix + "*").count(1000).bui... | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L112
- ev#3 owner=org.springframework.data.redis.connection.RedisKeyCommands | method=scan | snippet=connection.scan(options) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L117
- ev#4 owner=org.springframework.data.redis.core.RedisTemplate | method=delete | snippet=redisTemplate.delete(keys) | branch=L124 if (!keys.isEmpty()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L125
- ev#5 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L128
- ev#6 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L128

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 zp_member_guide ← operation=memberGuideMapper.updateByPrimaryKeySelective(guide) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L207

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 0 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminMemberGuideController sig=update(java.lang.Integer,com.shy.db.entity.TkMemberGuide) file=xhy-api/src/main/java/com/shy/admin/controller/AdminMemberGuideController.java#L106-L119 incomingBranch=None
```java
 106:     /**
 107:      * @desc 编辑
 108:      */
 109:     @PostMapping("/update")
 110:     @Operation(summary = "修改会员风采")
 111:     public Object update(@RequestShId Integer shId, TkMemberGuide guide) {
 112:         if (guide.getId() == null) {
 113:             return ResponseUtil.badArgument();
 114:         }
 115:         // 修改前按 id + 登录租户校验归属
 116:         guide.setShId(shId);
 117:         memberGuideService.update(guide, shId);
 118:         return ResponseUtil.ok();
 119:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.MemberGuideServiceImpl sig=update(com.shy.db.entity.TkMemberGuide,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L211-L221 incomingBranch=None
```java
 211:     @Override
 212:     @Transactional(rollbackFor = Exception.class)
 213:     public void update(TkMemberGuide guide, Integer shId) {
 214:         // 修改前按 id + 租户确认归属
 215:         TkMemberGuide memberGuide = memberGuideMapper.selectByPrimaryKeyWithTenant(guide.getId(), shId);
 216:         if (memberGuide == null) {
 217:             throw new ValidateException("会员风采不存在！");
 218:         }
 219:         guide.setShId(shId);
 220:         update(guide);
 221:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.MemberGuideServiceImpl sig=update(com.shy.db.entity.TkMemberGuide) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L204-L209 incomingBranch=None
```java
 204:     @Override
 205:     @Transactional(rollbackFor = Exception.class)
 206:     public void update(TkMemberGuide guide) {
 207:         memberGuideMapper.updateByPrimaryKeySelective(guide);
 208:         redisUtil.batchDel(Constants.PC_MEMBER_GUIDE + guide.getShId());
 209:     }
```

### [4] role=other depth=3 class=com.shy.common.util.RedisUtil sig=batchDel(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L106-L130 incomingBranch=None
```java
 106:     /**
 107:      * 根据通配符删除key,key自动追加通配符*
 108:      */
 109:     public void batchDel(String prefix) {
 110:         try {
 111:             Set<String> keys = new HashSet<>();
 112:             redisTemplate.execute((RedisCallback<Void>) connection -> {
 113:                 ScanOptions options = ScanOptions.scanOptions()
 114:                         .match(prefix + "*")
 115:                         .count(1000)
 116:                         .build();
 117:                 try (Cursor<byte[]> cursor = connection.scan(options)) {
 118:                     while (cursor.hasNext()) {
 119:                         keys.add(new String(cursor.next()));
 120:                     }
 121:                 }
 122:                 return null;
 123:             });
 124:             if (!keys.isEmpty()) {
 125:                 redisTemplate.delete(keys);
 126:             }
 127:         } finally {
 128:             RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory());
 129:         }
 130:     }
```
