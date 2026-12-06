# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::6dcddca6c26de681`
- routeId: `6dcddca6c26de681`
- service: `xhy-api`
- complexity: `BRANCHED`
- methods: POST
- declaredPath: `/admin/activity_prize/update`
- resolvedPath: `/admin/activity_prize/update`
- controller: `AdminActivityPrizeController`
- handlerSignature: `com.shy.admin.controller.AdminActivityPrizeController#updatePrize(com.shy.db.entity.TkActivityPrize,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityPrizeController.java`
- handlerSummary: 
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
| prize | modelAttribute | com.shy.db.entity.TkActivityPrize | False |  |  |
| shId | context | java.lang.Integer | False |  | tenant.shId |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 3 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（3 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeServiceImpl.java#L83`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeServiceImpl.java#L50`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeServiceImpl.java#L54`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeServiceImpl.java#L83`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeServiceImpl.java#L50`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeServiceImpl.java#L54`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_activity, zp_activity_prize
- tablesWritten: zp_activity_prize

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_activity_prize | operation=activityPrizeMapper.selectByPrimaryKeyWithTenant(prize.getId(),prize.getShId()) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeServiceImpl.java#L81 | via=dao-method-heuristic
- #2 | kind=write | sqlOp=DML | table=zp_activity_prize | operation=activityPrizeMapper.updateByPrimaryKeySelective(prize) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeServiceImpl.java#L88 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #3 | kind=write | sqlOp=UPDATE | table=zp_activity_prize | operation=activityPrizeMapper.setWorthNull(prize.getId()) | branch=L89 if (prize.getWorth() == null) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeServiceImpl.java#L90 | xmlEvidence=xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/TkActivityPrizeMapper.xml#L36-41
- #4 | kind=read | sqlOp=SELECT | table=xhy_activity | operation=activityMapper.selectByPrimaryKeyWithTenant(activityId,shId) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeServiceImpl.java#L52 | via=dao-method-heuristic

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L82 if (oldPrize == null || Objects.equals(oldPrize.getDeleted(),1)) | snippet=new ValidateException("未找到奖品信息！") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeServiceImpl.java#L83
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L49 if (activityId == null || shId == null) | snippet=new ValidateException("活动不存在！") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeServiceImpl.java#L50
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L53 if (activity == null || Objects.equals(activity.getDeleted(),1)) | snippet=new ValidateException("活动不存在！") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeServiceImpl.java#L54

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 zp_activity_prize ← operation=activityPrizeMapper.updateByPrimaryKeySelective(prize) callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeServiceImpl.java#L88
- 表 zp_activity_prize ← operation=activityPrizeMapper.setWorthNull(prize.getId()) callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeServiceImpl.java#L90；branch=L89 if (prize.getWorth() == null)

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 1 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminActivityPrizeController sig=updatePrize(com.shy.db.entity.TkActivityPrize,java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminActivityPrizeController.java#L35-L43 incomingBranch=None
```java
  35:     @PostMapping("/update")
  36:     public Object updatePrize(@Validated(Valid.Update.class) TkActivityPrize prize, @RequestShId Integer shId) {
  37:         // 更新不能影响排序
  38:         prize.setSortOrder(null);
  39:         prize.setShId(shId);
  40:         activityPrizeService.update(prize);
  41: 
  42:         return ResponseUtil.ok();
  43:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ActivityPrizeServiceImpl sig=update(com.shy.db.entity.TkActivityPrize) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeServiceImpl.java#L79-L93 incomingBranch=None
```java
  79:     @Override
  80:     public int update(TkActivityPrize prize) {
  81:         TkActivityPrize oldPrize = activityPrizeMapper.selectByPrimaryKeyWithTenant(prize.getId(), prize.getShId());
  82:         if (oldPrize == null || Objects.equals(oldPrize.getDeleted(), 1)) {
  83:             throw new ValidateException("未找到奖品信息！");
  84:         }
  85:         requireActivity(prize.getActivityId() == null ? oldPrize.getActivityId() : prize.getActivityId(), prize.getShId());
  86:         // 奖项所属活动不允许通过编辑接口漂移，避免把已有奖项挂到其他活动。
  87:         prize.setActivityId(oldPrize.getActivityId());
  88:         activityPrizeMapper.updateByPrimaryKeySelective(prize);
  89:         if (prize.getWorth() == null) {
  90:             activityPrizeMapper.setWorthNull(prize.getId());
  91:         }
  92:         return 1;
  93:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ActivityPrizeServiceImpl sig=requireActivity(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeServiceImpl.java#L45-L56 incomingBranch=None
```java
  45:     /**
  46:      * 管理端维护奖项前先确认活动属于当前登录租户，避免仅凭 activityId 跨协会写入或排序。
  47:      */
  48:     private void requireActivity(Integer activityId, Integer shId) {
  49:         if (activityId == null || shId == null) {
  50:             throw new ValidateException("活动不存在！");
  51:         }
  52:         XhyActivity activity = activityMapper.selectByPrimaryKeyWithTenant(activityId, shId);
  53:         if (activity == null || Objects.equals(activity.getDeleted(), 1)) {
  54:             throw new ValidateException("活动不存在！");
  55:         }
  56:     }
```
