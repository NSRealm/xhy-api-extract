# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::dadaa64e3725d1db`
- routeId: `dadaa64e3725d1db`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/admin/prize_user/getPrizeUserByCheckListV2`
- resolvedPath: `/admin/prize_user/getPrizeUserByCheckListV2`
- controller: `AdminActivityPrizeUserController`
- handlerSignature: `com.shy.admin.controller.AdminActivityPrizeUserController#getPrizeUserBatchList(com.shy.db.entity.TkActivityPrizeUser,java.lang.Integer,java.lang.String,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityPrizeUserController.java`
- handlerSummary: 批量抽奖
- handlerDoc: 批量抽取
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| prizeUser | modelAttribute | com.shy.db.entity.TkActivityPrizeUser | False |  |  |
| reserveNum | query | java.lang.Integer | True |  |  |
| agendaNum | query | java.lang.String | False |  |  |
| shId | context | java.lang.Integer | False |  | tenant.shId |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 456 | json | application/json |  |
| 2 | return | 200 | 0 | json | application/json |  |
| 3 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 4 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 6 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（3 处） |
证据：
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L836`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L453`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L1617`
  - responses[6].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L836`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L453`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L1617`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_member, xhy_sign_up_info, xhy_sign_up_user, xhy_user, zp_activity_agenda_user, zp_activity_prize, zp_activity_prize_reduser, zp_activity_prize_user
- tablesWritten: zp_activity_prize_reduser, zp_activity_prize_user

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_activity_prize | operation=activityPrizeMapper.selectByPrimaryKeyWithTenant(prizeId,shId) | branch=L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000)) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L181 | via=dao-method-heuristic
- #2 | kind=read | sqlOp=SELECT | table=zp_activity_prize_user | operation=activityPrizeUserMapper.selectCount(record) | branch=L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000)) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L240 | via=SelectCountMapper.selectCount
- #3 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=activityUserMapper.getListByAgendaId(shId,signUpInfo.getId(),Long.parseLong(s)) | branch=L221 if (!StringUtils.isBlank(agendaNum)) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L224 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L660-669
- #4 | kind=read | sqlOp=SELECT | table=zp_activity_agenda_user | operation=activityUserMapper.getListByAgendaId(shId,signUpInfo.getId(),Long.parseLong(s)) | branch=L221 if (!StringUtils.isBlank(agendaNum)) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L224 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L660-669
- #5 | kind=read | sqlOp=SELECT | table=zp_activity_prize_user | operation=activityPrizeUserMapper.selectByExample(example) | branch=L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000)) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L312 | via=SelectByExampleMapper.selectByExample
- #6 | kind=write | sqlOp=DML | table=zp_activity_prize_user | operation=activityPrizeUserMapper.insertSelective(prizeUser) | branch=L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000)) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L296 | via=InsertSelectiveMapper.insertSelective
- #7 | kind=read | sqlOp=SELECT | table=xhy_sign_up_info | operation=signUpInfoMapper.selectByExampleLimitOne(example) | branch=L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000)) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L452 | via=dao-method-heuristic
- #8 | kind=read | sqlOp=SELECT | table=zp_activity_prize_reduser | operation=activityPrizeReduserMapper.selectByExample(example) | branch=L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000)) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeReduserServiceImpl.java#L69 | via=SelectByExampleMapper.selectByExample
- #9 | kind=read | sqlOp=SELECT | table=zp_activity_prize_reduser | operation=activityPrizeReduserMapper.selectByExample(example) | branch=L256 else !(!redList.isEmpty()) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeReduserServiceImpl.java#L78 | via=SelectByExampleMapper.selectByExample
- #10 | kind=write | sqlOp=DML | table=zp_activity_prize_reduser | operation=activityPrizeReduserMapper.updateByExampleSelective(record,example) | branch=L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000)) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeReduserServiceImpl.java#L89 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #11 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=signUpUserMapper.getCheckUserList(shId,suId,checkTime) | branch=L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000)) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpCheckServiceImpl.java#L75 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L102-124 | dynamicTags=if
- #12 | kind=read | sqlOp=SELECT | table=xhy_user | operation=signUpUserMapper.getCheckUserList(shId,suId,checkTime) | branch=L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000)) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpCheckServiceImpl.java#L75 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L102-124 | dynamicTags=if
- #13 | kind=read | sqlOp=SELECT | table=xhy_member | operation=signUpUserMapper.getCheckUserList(shId,suId,checkTime) | branch=L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000)) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpCheckServiceImpl.java#L75 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L102-124 | dynamicTags=if
- #14 | kind=read | sqlOp=SELECT | table=xhy_sign_up_info | operation=signUpInfoMapper.selectByPrimaryKey(id) | branch=L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000)) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L61 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #15 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | branch=L287 if (null != activityUser) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #16 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=signUpUserMapper.selectCheckUserIdList(shId,suId,isMember) | branch=L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000)) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpCheckServiceImpl.java#L80 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L126-137 | dynamicTags=if
- #17 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=signUpUserMapper.selectByPrimaryKey(id) | branch=L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000)) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L84 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L834 if (signUpInfo == null) | snippet=new ValidateException("未找到活动信息！") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L836
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000)) | snippet=AssertUtils.error(signUpInfo == null,"未找到报名配置！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L453
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L1616 if (signUpUser == null) | snippet=new ValidateException("未找到报名人员信息！") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L1617

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.ActivityPrizeUserServiceImpl | method=getPrizeUserListBatch(com.shy.db.entity.TkActivityPrizeUser,java.lang.Integer,java.lang.String) | evidence=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L171
- tx#2 annotation=DataSource | src=@DataSource(DataSourceType.WRITE) | classFqn=com.shy.db.service.impl.ActivityPrizeUserServiceImpl | method=getPrizeUserListBatch(com.shy.db.entity.TkActivityPrizeUser,java.lang.Integer,java.lang.String) | evidence=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L172

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=tryLock | snippet=redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000) | evidence=xhy-api/src/main/java/com/shy/admin/controller/AdminActivityPrizeUserController.java#L83
- ev#2 owner=com.shy.common.util.RedisUtil | method=del | snippet=redisUtil.del(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId()) | branch=L90 if (locked) | evidence=xhy-api/src/main/java/com/shy/admin/controller/AdminActivityPrizeUserController.java#L91
- ev#3 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L637
- ev#4 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L641
- ev#5 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L641
- ev#6 owner=org.springframework.data.redis.core.RedisTemplate | method=delete | snippet=redisTemplate.delete(key[0]) | branch=L93 if (key.length == 1) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L95
- ev#7 owner=org.springframework.data.redis.core.RedisTemplate | method=delete | snippet=redisTemplate.delete((Collection<String>)CollectionUtils.arrayToList(key)) | branch=L93 else !(key.length == 1) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L97
- ev#8 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L90 if (locked) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L101
- ev#9 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L90 if (locked) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L101

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 zp_activity_prize_user ← operation=activityPrizeUserMapper.insertSelective(prizeUser) callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L296；branch=L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000))
- 表 zp_activity_prize_reduser ← operation=activityPrizeReduserMapper.updateByExampleSelective(record,example) callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeReduserServiceImpl.java#L89；branch=L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000))

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 17 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447, 456

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminActivityPrizeUserController sig=getPrizeUserBatchList(com.shy.db.entity.TkActivityPrizeUser,java.lang.Integer,java.lang.String,java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminActivityPrizeUserController.java#L72-L95 incomingBranch=None
```java
  72:     /**
  73:      * 批量抽取
  74:      */
  75:     @GetMapping("/getPrizeUserByCheckListV2")
  76:     @Operation(summary = "批量抽奖")
  77:     public Object getPrizeUserBatchList(@Validated TkActivityPrizeUser prizeUser, @RequestParam Integer reserveNum, String agendaNum, @RequestShId Integer shId) {
  78:         prizeUser.setShId(shId);
  79:         List<TkActivityPrizeUser> list;
  80:         // 只有真正拿到锁的请求才允许释放，避免抢锁失败时误删其他请求的锁。
  81:         boolean locked = false;
  82:         try {
  83:             if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(), 60000)) {
  84:                 locked = true;
  85:                 list = activityPrizeUserService.getPrizeUserListBatch(prizeUser, reserveNum, agendaNum);
  86:             } else {
  87:                 return ResponseUtil.fail(456, "系统处理中！");
  88:             }
  89:         }finally {
  90:             if (locked) {
  91:                 redisUtil.del(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId());
  92:             }
  93:         }
  94:         return ResponseUtil.ok(list);
  95:     }
```

### [2] role=other depth=1 class=com.shy.common.util.RedisUtil sig=tryLock(java.lang.String,long) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L628-L643 incomingBranch=None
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

### [3] role=service depth=1 class=com.shy.db.service.impl.ActivityPrizeUserServiceImpl sig=getPrizeUserListBatch(com.shy.db.entity.TkActivityPrizeUser,java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L170-L215 incomingBranch=L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000))
```java
 170:     @Override
 171:     @Transactional(rollbackFor = Exception.class)
 172:     @DataSource(DataSourceType.WRITE)
 173:     public List<TkActivityPrizeUser> getPrizeUserListBatch(TkActivityPrizeUser prizeUser, Integer reserveNum, String agendaNum) {
 174:         Integer shId = prizeUser.getShId();
 175:         Integer prizeId = prizeUser.getPrizeId();
 176:         Integer activityId = prizeUser.getActivityId();
 177:         String prizeLevel = prizeUser.getPrizeLevel();
 178:         //已中奖人数
 179:         int prizedCount = getPrizedCount(shId, prizeId, activityId);
 180: 
 181:         TkActivityPrize prize = activityPrizeMapper.selectByPrimaryKeyWithTenant(prizeId, shId);
 182:         if (null == prize || Objects.equals(prize.getDeleted(), 1)
 183:                 || !Objects.equals(prize.getActivityId(), activityId)) {
 184:             return Lists.newArrayList();
 185:         }
 186: 
 187:         int remainCount = prize.getPrizeCount() - prizedCount;
 188:         if (remainCount == 0) {
 189:             return Lists.newArrayList();
 190:         }
 191: 
 192:         if (prize.getBatchLottery() == null) {
 193:             prize.setBatchLottery(1);
 194:         } else {
 195:             prize.setBatchLottery(Math.min(remainCount, prize.getBatchLottery()));
 196:         }
 197:         List<Long> boundUserIds = filtrateUserByAgendaId(shId, activityId, agendaNum);
 198:         List<TkActivityPrizeUser> list = new ArrayList<>();
 199: 
 200:         // 获取当前活动所有中过奖的用户id
 201:         Set<Long> userIds = new HashSet<>(findUserIdByActivityIdAndPrizeId(shId, activityId, null));
 202:         // 获取活动报名已签到的人员id
 203:         List<Long> signUpUserIds = signUpUserService.getCheckUserList(shId, activityId, null).stream()
 204:                 .map(ActivityUserVo::getUserId)
 205:                 .collect(Collectors.toList());
 206:         for (int i = 0; i < prize.getBatchLottery(); i++) {
 207:             TkActivityPrizeUser user = getPrizeUserForEach(prizeLevel, shId, activityId, prizeId, reserveNum,
 208:                     boundUserIds, agendaNum, userIds.size() == signUpUserIds.size());
 209:             if (null != user) {
 210:                 list.add(user);
 211:                 userIds.add(user.getActUserId());
 212:             }
 213:         }
 214:         return list;
 215:     }
```

### [4] role=other depth=1 class=com.shy.common.util.RedisUtil sig=del(java.lang.String[]) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L84-L104 incomingBranch=L90 if (locked)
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

### [5] role=service depth=2 class=com.shy.db.service.impl.ActivityPrizeUserServiceImpl sig=getPrizedCount(java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L234-L241 incomingBranch=L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000))
```java
 234:     private int getPrizedCount(Integer shId, Integer prizeId, Integer activityId) {
 235:         TkActivityPrizeUser record = new TkActivityPrizeUser();
 236:         record.setShId(shId);
 237:         record.setPrizeId(prizeId);
 238:         record.setActivityId(activityId);
 239:         record.setDeleted(0);
 240:         return activityPrizeUserMapper.selectCount(record);
 241:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.ActivityPrizeUserServiceImpl sig=filtrateUserByAgendaId(java.lang.Integer,java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L218-L232 incomingBranch=L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000))
```java
 218:     private List<Long> filtrateUserByAgendaId(Integer shId, Integer activityId, String agendaNum) {
 219:         List<Long> userIdList = new ArrayList<>();
 220:         XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(shId, activityId.longValue());
 221:         if (!StringUtils.isBlank(agendaNum)) {
 222:             String[] agendaId = agendaNum.split(",");
 223:             for (String s : agendaId) {
 224:                 List<XhySignUpUser> list = activityUserMapper.getListByAgendaId(shId, signUpInfo.getId(), Long.parseLong(s));
 225:                 if (list.isEmpty()) {
 226:                     continue;
 227:                 }
 228:                 list.forEach(e -> userIdList.add(e.getId()));
 229:             }
 230:         }
 231:         return userIdList.stream().filter(Objects::nonNull).collect(Collectors.toList());
 232:     }
```

### [7] role=service depth=2 class=com.shy.db.service.impl.ActivityPrizeUserServiceImpl sig=findUserIdByActivityIdAndPrizeId(java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L302-L313 incomingBranch=L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000))
```java
 302:     public List<Long> findUserIdByActivityIdAndPrizeId(Integer shId, Integer activityId, Integer prizeId) {
 303:         ZPExample example = new ZPExample(TkActivityPrizeUser.class);
 304:         Example.Criteria criteria = example.or()
 305:                 .andEqualTo("shId", shId)
 306:                 .andEqualTo("activityId", activityId)
 307:                 .andEqualTo("deleted", 0);
 308:         if (prizeId != null) {
 309:             criteria.andEqualTo("prizeId", prizeId);
 310:         }
 311:         example.selectProperties("actUserId");
 312:         return activityPrizeUserMapper.selectByExample(example).stream().map(TkActivityPrizeUser::getActUserId).collect(Collectors.toList());
 313:     }
```

### [8] role=service depth=2 class=com.shy.db.service.impl.ActivityUserServiceImpl sig=getCheckUserList(java.lang.Integer,java.lang.Integer,java.util.Date) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L831-L839 incomingBranch=L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000))
```java
 831:     @Override
 832:     public List<ActivityUserVo> getCheckUserList(Integer shId, Integer activityId, Date checkTime) {
 833:         XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(shId, activityId.longValue());
 834:         if (signUpInfo == null) {
 835:             logger.error("========未找到活动信息，activityId:{}", activityId);
 836:             throw new ValidateException("未找到活动信息！");
 837:         }
 838:         return signUpUserService.getCheckUserList(shId, signUpInfo.getId(), checkTime);
 839:     }
```

### [9] role=service depth=2 class=com.shy.db.service.impl.ActivityPrizeUserServiceImpl sig=getPrizeUserForEach(java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.util.List,java.lang.String,boolean) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L243-L300 incomingBranch=L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000))
```java
 243:     public TkActivityPrizeUser getPrizeUserForEach(String prizeLevel, Integer shId, Integer activityId,
 244:                                                    Integer prizeId, Integer reserveNum, List<Long> boundUserIds,
 245:                                                    String agendaNum, boolean isRepeat) {
 246:         //奖项红名单
 247:         List<Long> list = signUpUserService.selectCheckUserIdList(shId, activityId, reserveNum > 0);
 248: 
 249:         //当该抽奖绑定了议程时，根据参加了该议程的报名者过滤待中奖的人
 250:         if (!StringUtils.isBlank(agendaNum)) {
 251:             list = list.stream().filter(boundUserIds::contains).collect(Collectors.toList());
 252:         }
 253: 
 254:         List<Long> redList = activityPrizeReduserService.selectListByPrizeId(shId, prizeId);
 255:         //红名单已抽完或未设置红名单
 256:         if (!redList.isEmpty()) {
 257:             //获取参与抽奖人员列表
 258:             list = redList;
 259:         } else {
 260:             //移除别的奖项的中奖红名单
 261:             List<Long> userIdList = activityPrizeReduserService.selectUserIdListByActivityId(shId, activityId);
 262:             list.removeAll(userIdList);
 263:         }
 264:         // isRepeat代表是否可以重复抽奖
 265:         list.removeAll(findUserIdByActivityIdAndPrizeId(shId, activityId, isRepeat ? prizeId : null));
 266: 
 267:         if (list.isEmpty()) {
 268:             return null;
 269:         }
 270: 
 271:         Random random = new Random();
 272:         int n = random.nextInt(list.size());
 273:         Long actUserId = list.get(n);
 274: 
 275:         TkActivityPrizeUser prizeUser = new TkActivityPrizeUser();
 276:         prizeUser.setShId(shId);
 277:         prizeUser.setActivityId(activityId);
 278:         prizeUser.setPrizeId(prizeId);
 279:         prizeUser.setDeleted(0);
 280:         prizeUser.setCancel(0);
 281:         prizeUser.setActUserId(actUserId);
 282:         prizeUser.setPrizeLevel(prizeLevel);
 283:         prizeUser.setReserveNum(reserveNum);
 284: 
 285:         // 中奖姓名使用本场报名资料，头像仍取用户头像。
 286:         XhySignUpUser activityUser = signUpUserService.getById(actUserId);
 287:         if (null != activityUser) {
 288:             prizeUser.setUserId(activityUser.getUserId());
 289:             prizeUser.setUsername(activityUser.getUsername());
 290:             XhyUser user = userService.getById(activityUser.getUserId());
 291:             if (user != null) {
 292:                 prizeUser.setUserImage(user.getOwnAvatar());
 293:             }
 294:         }
 295: 
 296:         activityPrizeUserMapper.insertSelective(prizeUser);
 297:         //删除红名单
 298:         activityPrizeReduserService.deleteByUserIdActivityId(actUserId, shId, activityId);
 299:         return prizeUser;
 300:     }
```

### [10] role=service depth=3 class=com.shy.db.service.impl.SignUpInfoServiceImpl sig=getSignUpInfoBySubjectIdAndShId(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L446-L455 incomingBranch=L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000))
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

### [11] role=service depth=3 class=com.shy.db.service.impl.SignUpUserServiceImpl sig=getCheckUserList(java.lang.Integer,java.lang.Long,java.util.Date) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L77-L80 incomingBranch=L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000))
```java
  77:     @Override
  78:     public List<ActivityUserVo> getCheckUserList(Integer shId, Long suId, Date checkTime) {
  79:         return signUpCheckService.getCheckUserList(shId, suId, checkTime);
  80:     }
```

### [12] role=service depth=3 class=com.shy.db.service.impl.ActivityUserServiceImpl sig=selectCheckUserIdList(java.lang.Integer,java.lang.Integer,boolean) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L962-L966 incomingBranch=L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000))
```java
 962:     @Override
 963:     public List<Long> selectCheckUserIdList(Integer shId, Integer activityId, boolean isMember) {
 964:         XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(shId, activityId.longValue());
 965:         return signUpUserService.selectCheckUserIdList(shId, signUpInfo.getId(), isMember);
 966:     }
```

### [13] role=service depth=3 class=com.shy.db.service.impl.ActivityPrizeReduserServiceImpl sig=selectListByPrizeId(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeReduserServiceImpl.java#L64-L71 incomingBranch=L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000))
```java
  64:     @Override
  65:     public List<Long> selectListByPrizeId(Integer shId, Integer prizeId) {
  66:         ZPExample example = new ZPExample(TkActivityPrizeReduser.class);
  67:         example.or().andEqualTo("shId", shId).andEqualTo("prizeId", prizeId).andEqualTo("deleted", 0);
  68:         example.selectProperties("actUserId");
  69:         return activityPrizeReduserMapper.selectByExample(example).stream().map(TkActivityPrizeReduser::getActUserId)
  70:                 .collect(Collectors.toList());
  71:     }
```

### [14] role=service depth=3 class=com.shy.db.service.impl.ActivityPrizeReduserServiceImpl sig=selectUserIdListByActivityId(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeReduserServiceImpl.java#L73-L80 incomingBranch=L256 else !(!redList.isEmpty())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [15] role=service depth=3 class=com.shy.db.service.impl.ActivityUserServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L1613-L1622 incomingBranch=L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [16] role=service depth=3 class=com.shy.db.service.impl.UserServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116 incomingBranch=L287 if (null != activityUser)
```java
 113:     @Override
 114:     public XhyUser getById(Long userId) {
 115:         return userQueryService.getById(userId);
 116:     }
```

### [17] role=service depth=3 class=com.shy.db.service.impl.ActivityPrizeReduserServiceImpl sig=deleteByUserIdActivityId(java.lang.Long,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeReduserServiceImpl.java#L82-L90 incomingBranch=L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=4 class=com.shy.db.service.impl.SignUpCheckServiceImpl sig=getCheckUserList(java.lang.Integer,java.lang.Long,java.util.Date) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpCheckServiceImpl.java#L73-L76 incomingBranch=L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=service depth=4 class=com.shy.db.service.impl.SignUpUserServiceImpl sig=selectCheckUserIdList(java.lang.Integer,java.lang.Long,boolean) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L82-L85 incomingBranch=L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=4 class=com.shy.db.service.impl.SignUpUserServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L144-L147 incomingBranch=L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=4 class=com.shy.db.service.impl.SignUpInfoServiceImpl sig=getSignUpInfoById(java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L59-L62 incomingBranch=L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=service depth=4 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47 incomingBranch=L287 if (null != activityUser)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=5 class=com.shy.db.service.impl.SignUpCheckServiceImpl sig=selectCheckUserIdList(java.lang.Integer,java.lang.Long,boolean) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpCheckServiceImpl.java#L78-L81 incomingBranch=L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=5 class=com.shy.db.service.impl.SignUpUserBasicServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L82-L85 incomingBranch=L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
