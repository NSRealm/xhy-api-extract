# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::fcf40baed1dcf601`
- routeId: `fcf40baed1dcf601`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/banquet/autoSeat`
- resolvedPath: `/admin/banquet/autoSeat`
- controller: `AdminActivityBanquetController`
- handlerSignature: `com.shy.admin.controller.AdminActivityBanquetController#autoSeat(java.lang.Integer,java.lang.Integer,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java`
- handlerSummary: 自动排座
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | context | java.lang.Integer | False |  | tenant.shId |
| activityId | queryOrForm | java.lang.Integer | True |  |  |
| resourceId | queryOrForm | java.lang.Integer | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（8 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java#L260`、`xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java#L283`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L797`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java#L260`、`xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java#L283`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L797`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_activity, xhy_member, xhy_sign_up_info, xhy_sign_up_user, xhy_sign_user_tag, xhy_user, zp_activity_agenda_user, zp_activity_resource, zp_activity_resource_group, zp_activity_resource_user, zp_activity_tag, zp_job
- tablesWritten: zp_activity_resource_user

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=activityUserMapper.getUserListForBanquet(signUpInfo.getId(),resourceId,signUpInfo.getShId(),null,false,resource.getAgendaId(),0,1,null) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L805 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L248-341 | dynamicTags=if
- #2 | kind=read | sqlOp=SELECT | table=xhy_user | operation=activityUserMapper.getUserListForBanquet(signUpInfo.getId(),resourceId,signUpInfo.getShId(),null,false,resource.getAgendaId(),0,1,null) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L805 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L248-341 | dynamicTags=if
- #3 | kind=read | sqlOp=SELECT | table=xhy_member | operation=activityUserMapper.getUserListForBanquet(signUpInfo.getId(),resourceId,signUpInfo.getShId(),null,false,resource.getAgendaId(),0,1,null) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L805 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L248-341 | dynamicTags=if
- #4 | kind=read | sqlOp=SELECT | table=zp_job | operation=activityUserMapper.getUserListForBanquet(signUpInfo.getId(),resourceId,signUpInfo.getShId(),null,false,resource.getAgendaId(),0,1,null) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L805 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L248-341 | dynamicTags=if
- #5 | kind=read | sqlOp=SELECT | table=zp_activity_tag | operation=activityUserMapper.getUserListForBanquet(signUpInfo.getId(),resourceId,signUpInfo.getShId(),null,false,resource.getAgendaId(),0,1,null) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L805 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L248-341 | dynamicTags=if
- #6 | kind=read | sqlOp=SELECT | table=zp_activity_agenda_user | operation=activityUserMapper.getUserListForBanquet(signUpInfo.getId(),resourceId,signUpInfo.getShId(),null,false,resource.getAgendaId(),0,1,null) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L805 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L248-341 | dynamicTags=if
- #7 | kind=read | sqlOp=SELECT | table=zp_activity_resource_user | operation=activityUserMapper.getUserListForBanquet(signUpInfo.getId(),resourceId,signUpInfo.getShId(),null,false,resource.getAgendaId(),0,1,null) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L805 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L248-341 | dynamicTags=if
- #8 | kind=read | sqlOp=SELECT | table=xhy_sign_user_tag | operation=activityUserMapper.getUserListForBanquet(signUpInfo.getId(),resourceId,signUpInfo.getShId(),null,false,resource.getAgendaId(),0,1,null) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L805 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L248-341 | dynamicTags=if
- #9 | kind=read | sqlOp=SELECT | table=zp_activity_resource_user | operation=resourceUserMapper.getBanquetUsersByGroupIds(groupIds) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L816 | xmlEvidence=xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/ZpActivityResourceUserMapper.xml#L32-58 | dynamicTags=foreach
- #10 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=resourceUserMapper.getBanquetUsersByGroupIds(groupIds) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L816 | xmlEvidence=xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/ZpActivityResourceUserMapper.xml#L32-58 | dynamicTags=foreach
- #11 | kind=read | sqlOp=SELECT | table=xhy_user | operation=resourceUserMapper.getBanquetUsersByGroupIds(groupIds) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L816 | xmlEvidence=xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/ZpActivityResourceUserMapper.xml#L32-58 | dynamicTags=foreach
- #12 | kind=write | sqlOp=DML | table=zp_activity_resource_user | operation=resourceUserMapper.batchInsertSelectiveWithoutGeneratedKeys(addList) | branch=L823 if (!addList.isEmpty()) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L824 | via=dao-method-heuristic
- #13 | kind=read | sqlOp=SELECT | table=zp_activity_resource | operation=activityResourceMapper.selectByPrimaryKeyWithTenant(resourceId,shId) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L617 | via=dao-method-heuristic
- #14 | kind=read | sqlOp=SELECT | table=xhy_activity | operation=activityMapper.selectByPrimaryKeyWithTenant(activityId,shId) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L892 | via=dao-method-heuristic
- #15 | kind=read | sqlOp=SELECT | table=zp_activity_resource | operation=activityResourceMapper.selectByPrimaryKey(resourceId) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L608 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #16 | kind=read | sqlOp=SELECT | table=xhy_sign_up_info | operation=signUpInfoMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L452 | via=dao-method-heuristic
- #17 | kind=read | sqlOp=SELECT | table=zp_activity_resource_group | operation=resourceGroupMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L501 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L259 if (resource == null) | snippet=new ValidateException("资源不存在！") | ev=xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java#L260
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L282 if (activityService.getByIdAndShId(activityId,shId) == null) | snippet=new ValidateException("活动不存在！") | ev=xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java#L283
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(resource == null,"未找到资源信息！") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L797
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(signUpInfo == null,"未找到报名配置信息！") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L799
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L802 if (!redisUtil.tryLock(lockKey,15 * 1000)) | snippet=new ValidateException("系统处理中，请稍后刷新查看！") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L803
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(customers.isEmpty(),"暂无未分配的宾客数据！") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L807
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(groups.isEmpty(),"请先添加资源组！") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L813
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(signUpInfo == null,"未找到报名配置！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L453
- #9 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=tryLock | snippet=redisUtil.tryLock(lockKey,15 * 1000) | evidence=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L802
- ev#2 owner=com.shy.common.util.RedisUtil | method=del | snippet=redisUtil.del(lockKey) | evidence=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L826
- ev#3 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L637
- ev#4 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L641
- ev#5 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L641
- ev#6 owner=org.springframework.data.redis.core.RedisTemplate | method=delete | snippet=redisTemplate.delete(key[0]) | branch=L93 if (key.length == 1) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L95
- ev#7 owner=org.springframework.data.redis.core.RedisTemplate | method=delete | snippet=redisTemplate.delete((Collection<String>)CollectionUtils.arrayToList(key)) | branch=L93 else !(key.length == 1) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L97
- ev#8 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L101
- ev#9 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L101

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 zp_activity_resource_user ← operation=resourceUserMapper.batchInsertSelectiveWithoutGeneratedKeys(addList) callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L824；branch=L823 if (!addList.isEmpty())

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 1 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminActivityBanquetController sig=autoSeat(java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java#L171-L178 incomingBranch=None
```java
 171:     @PostMapping("autoSeat")
 172:     @Operation(summary="自动排座")
 173:     public Object autoSeat(@RequestShId Integer shId, @RequestParam Integer activityId,@RequestParam Integer resourceId){
 174:         requireResource(resourceId, shId);
 175:         requireActivity(activityId, shId);
 176:         activityResourceService.autoSeat(activityId, resourceId);
 177:         return ResponseUtil.ok();
 178:     }
```

### [2] role=controller depth=1 class=com.shy.admin.controller.AdminActivityBanquetController sig=requireResource(java.lang.Integer,java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java#L254-L263 incomingBranch=None
```java
 254:     /**
 255:      * 资源必须属于当前租户，避免仅凭 resourceId 跨协会读写。
 256:      */
 257:     private ZpActivityResource requireResource(Integer resourceId, Integer shId) {
 258:         ZpActivityResource resource = activityResourceService.getResourceById(resourceId, shId);
 259:         if (resource == null) {
 260:             throw new ValidateException("资源不存在！");
 261:         }
 262:         return resource;
 263:     }
```

### [3] role=controller depth=1 class=com.shy.admin.controller.AdminActivityBanquetController sig=requireActivity(java.lang.Integer,java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java#L281-L285 incomingBranch=None
```java
 281:     private void requireActivity(Integer activityId, Integer shId) {
 282:         if (activityService.getByIdAndShId(activityId, shId) == null) {
 283:             throw new ValidateException("活动不存在！");
 284:         }
 285:     }
```

### [4] role=service depth=1 class=com.shy.db.service.impl.ActivityResourceServiceImpl sig=autoSeat(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L794-L827 incomingBranch=None
```java
 794:     @Override
 795:     public void autoSeat(Integer activityId, Integer resourceId) {
 796:         ZpActivityResource resource = getResourceById(resourceId);
 797:         AssertUtils.error(resource == null, "未找到资源信息！");
 798:         XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(resource.getShId(), activityId.longValue());
 799:         AssertUtils.error(signUpInfo == null, "未找到报名配置信息！");
 800: 
 801:         String lockKey = "AUTO_SEAT:" + resourceId;
 802:         if (!redisUtil.tryLock(lockKey, 15 * 1000)) {
 803:             throw new ValidateException("系统处理中，请稍后刷新查看！");
 804:         }
 805:         List<ActivityBanquetCustomer> customers = activityUserMapper.getUserListForBanquet(signUpInfo.getId(), resourceId, signUpInfo.getShId(),
 806:                 null, false, resource.getAgendaId(), 0, 1, null);
 807:         AssertUtils.error(customers.isEmpty(), "暂无未分配的宾客数据！");
 808: 
 809:         CopyOnWriteArrayList<Long> signUserIds = customers.stream().map(ActivityBanquetCustomer::getId)
 810:                 .collect(Collectors.toCollection(CopyOnWriteArrayList::new));
 811: 
 812:         List<ZpActivityResourceGroup> groups = getResourceGroups(resource.getShId(), activityId, resourceId);
 813:         AssertUtils.error(groups.isEmpty(), "请先添加资源组！");
 814: 
 815:         List<Integer> groupIds = groups.stream().map(ZpActivityResourceGroup::getId).collect(Collectors.toList());
 816:         List<ZpActivityResourceUser> userList = resourceUserMapper.getBanquetUsersByGroupIds(groupIds);
 817: 
 818:         Map<Integer, List<ZpActivityResourceUser>> groupMap = userList.stream().collect(Collectors.groupingBy(ZpActivityResourceUser::getGroupId));
 819:         List<ZpActivityResourceUser> addList = groups.stream().flatMap(e -> {
 820:             List<ZpActivityResourceUser> users = groupMap.getOrDefault(e.getId(), new ArrayList<>());
 821:             return getRandomCustomers(users, signUserIds, e).stream();
 822:         }).collect(Collectors.toList());
 823:         if (!addList.isEmpty()) {
 824:             resourceUserMapper.batchInsertSelectiveWithoutGeneratedKeys(addList);
 825:         }
 826:         redisUtil.del(lockKey);
 827:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.ActivityResourceServiceImpl sig=getResourceById(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L611-L618 incomingBranch=None
```java
 611:     @Override
 612:     public ZpActivityResource getResourceById(Integer resourceId, Integer shId) {
 613:         if (resourceId == null || shId == null) {
 614:             return null;
 615:         }
 616:         // 按资源主键 + 租户查，避免仅凭 resourceId 读到其他协会的宴会资源
 617:         return activityResourceMapper.selectByPrimaryKeyWithTenant(resourceId, shId);
 618:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.ActivityServiceImpl sig=getByIdAndShId(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L887-L893 incomingBranch=None
```java
 887:     @Override
 888:     public XhyActivity getByIdAndShId(Integer activityId, Integer shId) {
 889:         if (activityId == null || shId == null) {
 890:             return null;
 891:         }
 892:         return activityMapper.selectByPrimaryKeyWithTenant(activityId, shId);
 893:     }
```

### [7] role=service depth=2 class=com.shy.db.service.impl.ActivityResourceServiceImpl sig=getResourceById(java.lang.Integer) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L606-L609 incomingBranch=None
```java
 606:     @Override
 607:     public ZpActivityResource getResourceById(Integer resourceId) {
 608:         return activityResourceMapper.selectByPrimaryKey(resourceId);
 609:     }
```

### [8] role=service depth=2 class=com.shy.db.service.impl.SignUpInfoServiceImpl sig=getSignUpInfoBySubjectIdAndShId(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L446-L455 incomingBranch=None
```java
 446:     @Override
 447:     public XhySignUpInfo getSignUpInfoBySubjectIdAndShId(Integer shId, Long subjectId) {
 448:         ZPExample example = new ZPExample(XhySignUpInfo.class);
 449:         example.and().andEqualTo("subjectId", subjectId)
 450:                 .andEqualTo("shId", shId)
 451:                 .andEqualTo("deleted", 0);
 452:         XhySignUpInfo signUpInfo = signUpInfoMapper.selectByExampleLimitOne(example);
 453:         AssertUtils.error(signUpInfo == null, "未找到报名配置！");
 454:         return signUpInfo;
 455:     }
```

### [9] role=other depth=2 class=com.shy.common.util.RedisUtil sig=tryLock(java.lang.String,long) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L628-L643 incomingBranch=None
```java
 628:     /**
 629:      * 将键值对设定一个指定的时间timeout.
 630:      *
 631:      * @param key
 632:      * @param timeout 键值对缓存的时间，单位是毫秒
 633:      * @return 设置成功返回true，否则返回false
 634:      */
 635:     public boolean tryLock(String key, long timeout) {
 636:         try {
 637:             return Boolean.TRUE.equals(redisTemplate.opsForValue().setIfAbsent(key, 1, timeout, TimeUnit.MILLISECONDS));
 638:         }catch (Exception e){
 639:             return false;
 640:         }finally {
 641:             RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory());
 642:         }
 643:     }
```

### [10] role=service depth=2 class=com.shy.db.service.impl.ActivityResourceServiceImpl sig=getResourceGroups(java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L488-L502 incomingBranch=None
```java
 488:     /**
 489:      * 根据商会id 活动id 和资源id 查询 资源组
 490:      *
 491:      * @param shId       商会id
 492:      * @param activityId 活动id
 493:      * @param resourceId 资源组
 494:      */
 495:     @Override
 496:     public List<ZpActivityResourceGroup> getResourceGroups(Integer shId, Integer activityId, Integer resourceId) {
 497:         ZPExample example = new ZPExample(ZpActivityResourceGroup.class);
 498:         example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0)
 499:                 .andEqualTo("activityId", activityId).andEqualTo("resourceId", resourceId);
 500:         example.setOrderByClause("sort_order");
 501:         return resourceGroupMapper.selectByExample(example);
 502:     }
```

### [11] role=service depth=2 class=com.shy.db.service.impl.ActivityResourceServiceImpl sig=getRandomCustomers(java.util.List,java.util.List,com.shy.db.entity.ZpActivityResourceGroup) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L853-L872 incomingBranch=None
```java
 853:     private List<ZpActivityResourceUser> getRandomCustomers(List<ZpActivityResourceUser> users, List<Long> signUserIds,
 854:                                                             ZpActivityResourceGroup group) {
 855:         Set<Long> randomEleSet = RandomUtil.randomEleSet(signUserIds, Math.min(group.getSeatNum() - users.size(), signUserIds.size()));
 856:         signUserIds.removeIf(randomEleSet::contains);
 857:         Date now = new Date();
 858:         AtomicInteger maxSort = new AtomicInteger(users.size());
 859:         return randomEleSet.stream().map(e -> {
 860:             ZpActivityResourceUser item = new ZpActivityResourceUser();
 861:             item.setCreateTime(now);
 862:             item.setUpdateTime(now);
 863:             item.setActivityId(group.getActivityId());
 864:             item.setActUserId(e);
 865:             item.setResourceId(group.getResourceId());
 866:             item.setGroupId(group.getId());
 867:             item.setShId(group.getShId());
 868:             item.setSortOrder(maxSort.incrementAndGet());
 869:             item.setId(SequenceUtils.getLongSequence());
 870:             return item;
 871:         }).collect(Collectors.toList());
 872:     }
```

### [12] role=other depth=2 class=com.shy.common.util.RedisUtil sig=del(java.lang.String[]) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L84-L104 incomingBranch=None
```java
  84:     /**
  85:      * 删除缓存
  86:      *
  87:      * @param key 可以传一个值 或多个
  88:      */
  89:     @SuppressWarnings("unchecked")
  90:     public void del(String... key) {
  91:         try {
  92:             if (key != null && key.length > 0) {
  93:                 if (key.length == 1) {
  94:                     log.info("删除redis--key:{}", key[0]);
  95:                     redisTemplate.delete(key[0]);
  96:                 } else {
  97:                     redisTemplate.delete((Collection<String>) CollectionUtils.arrayToList(key));
  98:                 }
  99:             }
 100:         } finally {
 101:             RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory());
 102:         }
 103: 
 104:     }
```

### [13] role=other depth=3 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=None
```java
  95:     /**
  96:      * 产生下一个ID
  97:      *
  98:      * @return long
  99:      */
 100:     public static synchronized long getLongSequence() {
 101:         long nowTime = getNowTime();
 102:         if (nowTime < lastStamp) {
 103:             throw new RuntimeException("Clock moved backwards.  Refusing to generate id");
 104:         }
 105: 
 106:         if (nowTime == lastStamp) {
 107:             // 相同毫秒内，序列号自增
 108:             sequence = (sequence + 1) & MAX_SEQUENCE;
 109:             // 同一毫秒的序列数已经达到最大
 110:             if (sequence == 0L) {
 111:                 nowTime = getNextMill();
 112:             }
 113:         } else {
 114:             // 不同毫秒内，序列号置为0
 115:             sequence = 0L;
 116:         }
 117: 
 118:         lastStamp = nowTime;
 119:         // 时间戳部分
 120:         return (nowTime - START_STAMP) << TIMESTAMP_LEFT
 121:                 // 应用标识部分
 122:                 | appId << APP_LEFT
 123:                 // 序列号部分
 124:                 | sequence;
 125:     }
```

### [14] role=other depth=4 class=com.shy.common.util.SequenceUtils sig=getNowTime() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171 incomingBranch=None
```java
 169:     private static long getNowTime() {
 170:         return System.currentTimeMillis();
 171:     }
```

### [15] role=other depth=4 class=com.shy.common.util.SequenceUtils sig=getNextMill() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167 incomingBranch=L110 if (sequence == 0L)
```java
 161:     private static long getNextMill() {
 162:         long mill = getNowTime();
 163:         while (mill <= lastStamp) {
 164:             mill = getNowTime();
 165:         }
 166:         return mill;
 167:     }
```
