# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::bc3f6d835c3db2fe`
- routeId: `bc3f6d835c3db2fe`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/activityTag/batchAddTags`
- resolvedPath: `/admin/activityTag/batchAddTags`
- controller: `AdminActivityTagController`
- handlerSignature: `com.shy.admin.controller.AdminActivityTagController#batchAddTags(com.shy.common.dto.AcitivityTagDto)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityTagController.java`
- handlerSummary: 批量给主体添加标签
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [tenant.body-sh-id-rewrite] 管理端请求体 TenantShIdBody.shId 登录租户覆盖；evidence: `xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L24-L28`、`xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L24-L86`、`xhy-common/src/main/java/com/shy/common/dto/TenantShIdBody.java#L10-L18`、`xhy-common/src/main/java/com/shy/common/annotation/KeepBodyShId.java#L15-L19`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| acitivityTagDto | body | com.shy.common.dto.AcitivityTagDto | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（5 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L379`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L384`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L393`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_sign_up_user, xhy_sign_user_tag, zp_activity_tag
- tablesWritten: xhy_sign_up_user, xhy_sign_user_tag

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=DML | table=xhy_sign_user_tag | operation=userTagMapper.batchInsertSelectiveWithoutGeneratedKeys(addItems) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L446 | via=dao-method-heuristic
- #2 | kind=read | sqlOp=SELECT | table=zp_activity_tag | operation=tagMapper.selectByPrimaryKey(tagId) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L381 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #3 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=signUpUserMapper.selectCountByExample(example) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L401 | via=SelectCountByExampleMapper.selectCountByExample
- #4 | kind=read | sqlOp=SELECT | table=xhy_sign_user_tag | operation=userTagMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L371 | via=SelectByExampleMapper.selectByExample
- #5 | kind=read | sqlOp=SELECT | table=xhy_sign_user_tag | operation=userTagMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L364 | via=SelectByExampleMapper.selectByExample
- #6 | kind=read | sqlOp=SELECT | table=zp_activity_tag | operation=tagMapper.selectByExample(example) | branch=L457 if (userTagMap.containsKey(e)) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L331 | via=SelectByExampleMapper.selectByExample
- #7 | kind=write | sqlOp=DML | table=xhy_sign_up_user | operation=signUpUserMapper.updateByPrimaryKeySelective(signUpUser) | branch=L457 if (userTagMap.containsKey(e)) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserWriteSupport.java#L38 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #8 | kind=write | sqlOp=UPDATE | table=xhy_sign_up_user | operation=signUpUserMapper.clearTagId(shId,signUserId) | branch=L457 else !(userTagMap.containsKey(e)) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserWriteSupport.java#L45 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L55-61

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L378 if (tagId == null) | snippet=new ValidateException("标签不存在！") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L379
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L382 if (tag == null || Boolean.TRUE.equals(tag.getDeleted()) || !(Objects.equals(tag.getShId(),0) || Objects...) | snippet=new ValidateException("标签不存在！") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L384
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L392 if (CollectionUtils.isEmpty(signUserIds)) | snippet=new ValidateException("报名人员不能为空！") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L393
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L396 if (idList.isEmpty()) | snippet=new ValidateException("报名人员不能为空！") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L397
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L401 if (signUpUserMapper.selectCountByExample(example) != idList.size()) | snippet=new ValidateException("报名人员不存在！") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L402
- #6 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_sign_user_tag ← operation=userTagMapper.batchInsertSelectiveWithoutGeneratedKeys(addItems) callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L446
- 表 xhy_sign_up_user ← operation=signUpUserMapper.updateByPrimaryKeySelective(signUpUser) callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserWriteSupport.java#L38；branch=L457 if (userTagMap.containsKey(e))
- 表 xhy_sign_up_user ← operation=signUpUserMapper.clearTagId(shId,signUserId) callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserWriteSupport.java#L45；branch=L457 else !(userTagMap.containsKey(e))

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 3 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminActivityTagController sig=batchAddTags(com.shy.common.dto.AcitivityTagDto) file=xhy-api/src/main/java/com/shy/admin/controller/AdminActivityTagController.java#L72-L77 incomingBranch=None
```java
  72:     @PostMapping("batchAddTags")
  73:     @Operation(summary = "批量给主体添加标签")
  74:     public Object batchAddTags(@RequestBody @Validated AcitivityTagDto acitivityTagDto) {
  75:         activityTagService.batchAddTags(acitivityTagDto);
  76:         return ResponseUtil.ok();
  77:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ActivityTagServiceImpl sig=batchAddTags(com.shy.common.dto.AcitivityTagDto) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L422-L449 incomingBranch=None
```java
 422:     @Override
 423:     public void batchAddTags(AcitivityTagDto acitivityTagDto) {
 424:         requireAvailableTag(acitivityTagDto.getTagId(), acitivityTagDto.getShId());
 425:         requireSignUpUsers(acitivityTagDto.getSignUserIds(), acitivityTagDto.getShId());
 426:         List<XhySignUserTag> userTags = getBySignUserIdsAndTag(acitivityTagDto.getShId(), acitivityTagDto.getSignUserIds(), acitivityTagDto.getTagId());
 427:         List<Long> existSignUserIds = userTags.stream().map(XhySignUserTag::getSignUserId).collect(Collectors.toList());
 428:         if (CollUtil.isNotEmpty(existSignUserIds)) {
 429:             acitivityTagDto.getSignUserIds().removeAll(existSignUserIds);
 430:         }
 431:         // 全部已打过该标签时不需要再插入，也避免空 IN 查询
 432:         if (acitivityTagDto.getSignUserIds().isEmpty()) {
 433:             return;
 434:         }
 435:         List<XhySignUserTag> addItems = new ArrayList<>();
 436:         acitivityTagDto.getSignUserIds().forEach(e -> {
 437:             XhySignUserTag addItem = new XhySignUserTag();
 438:             addItem.setSignUserId(e);
 439:             addItem.setTagId(acitivityTagDto.getTagId());
 440:             addItem.setShId(acitivityTagDto.getShId());
 441:             addItem.setId(SequenceUtils.getLongSequence());
 442:             addItem.setCreateTime(new Date());
 443:             addItem.setUpdateTime(new Date());
 444:             addItems.add(addItem);
 445:         });
 446:         userTagMapper.batchInsertSelectiveWithoutGeneratedKeys(addItems);
 447: 
 448:         dealTag(acitivityTagDto.getShId(), acitivityTagDto.getSignUserIds());
 449:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ActivityTagServiceImpl sig=requireAvailableTag(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L374-L386 incomingBranch=None
```java
 374:     /**
 375:      * 校验标签存在且属于当前协会；shId=0 是系统默认标签，可用于所有协会。
 376:      */
 377:     private void requireAvailableTag(Long tagId, Integer shId) {
 378:         if (tagId == null) {
 379:             throw new ValidateException("标签不存在！");
 380:         }
 381:         TkActivityTag tag = tagMapper.selectByPrimaryKey(tagId);
 382:         if (tag == null || Boolean.TRUE.equals(tag.getDeleted())
 383:                 || !(Objects.equals(tag.getShId(), 0) || Objects.equals(tag.getShId(), shId))) {
 384:             throw new ValidateException("标签不存在！");
 385:         }
 386:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.ActivityTagServiceImpl sig=requireSignUpUsers(java.util.List,java.lang.Integer) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L388-L404 incomingBranch=None
```java
 388:     /**
 389:      * 批量打标签前校验报名人员都属于当前协会，避免借 suId 写入其他协会的报名记录。
 390:      */
 391:     private void requireSignUpUsers(List<Long> signUserIds, Integer shId) {
 392:         if (CollectionUtils.isEmpty(signUserIds)) {
 393:             throw new ValidateException("报名人员不能为空！");
 394:         }
 395:         List<Long> idList = signUserIds.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
 396:         if (idList.isEmpty()) {
 397:             throw new ValidateException("报名人员不能为空！");
 398:         }
 399:         ZPExample example = new ZPExample(XhySignUpUser.class);
 400:         example.or().andEqualTo("shId", shId).andIn("id", idList).andEqualTo("deleted", 0);
 401:         if (signUpUserMapper.selectCountByExample(example) != idList.size()) {
 402:             throw new ValidateException("报名人员不存在！");
 403:         }
 404:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.ActivityTagServiceImpl sig=getBySignUserIdsAndTag(java.lang.Integer,java.util.List,java.lang.Long) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L367-L372 incomingBranch=None
```java
 367:     private List<XhySignUserTag> getBySignUserIdsAndTag(Integer shId, List<Long> signUserIds, Long tagId) {
 368:         ZPExample example = new ZPExample(XhySignUserTag.class);
 369:         example.or().andEqualTo("shId", shId).andIn("signUserId", signUserIds)
 370:                 .andEqualTo("tagId", tagId).andEqualTo("deleted", 0);
 371:         return userTagMapper.selectByExample(example);
 372:     }
```

### [6] role=other depth=2 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=None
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

### [7] role=service depth=2 class=com.shy.db.service.impl.ActivityTagServiceImpl sig=dealTag(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L451-L467 incomingBranch=None
```java
 451:     private void dealTag(Integer shId, List<Long> signUserIds) {
 452:         //冗余排序最靠前的tag
 453:         List<XhySignUserTag> newUserTags = getSignUserTagBySignUserIds(shId, signUserIds);
 454:         Map<Long, List<Long>> userTagMap = newUserTags.stream()
 455:                 .collect(Collectors.groupingBy(XhySignUserTag::getSignUserId, Collectors.mapping(XhySignUserTag::getTagId, Collectors.toList())));
 456:         signUserIds.forEach(e -> {
 457:             if (userTagMap.containsKey(e)) {
 458:                 Long minTagId = getMinTagId(userTagMap.get(e));
 459:                 XhySignUpUser signUpUser = new XhySignUpUser();
 460:                 signUpUser.setId(e);
 461:                 signUpUser.setTagId(minTagId);
 462:                 signUpUserWriteSupport.updateById(signUpUser);
 463:             } else {
 464:                 signUpUserWriteSupport.clearTagId(shId, e);
 465:             }
 466:         });
 467:     }
```

### [8] role=other depth=3 class=com.shy.common.util.SequenceUtils sig=getNowTime() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171 incomingBranch=None
```java
 169:     private static long getNowTime() {
 170:         return System.currentTimeMillis();
 171:     }
```

### [9] role=other depth=3 class=com.shy.common.util.SequenceUtils sig=getNextMill() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167 incomingBranch=L110 if (sequence == 0L)
```java
 161:     private static long getNextMill() {
 162:         long mill = getNowTime();
 163:         while (mill <= lastStamp) {
 164:             mill = getNowTime();
 165:         }
 166:         return mill;
 167:     }
```

### [10] role=service depth=3 class=com.shy.db.service.impl.ActivityTagServiceImpl sig=getSignUserTagBySignUserIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L358-L365 incomingBranch=None
```java
 358:     private List<XhySignUserTag> getSignUserTagBySignUserIds(Integer shId, List<Long> signUserIds) {
 359:         ZPExample example = new ZPExample(XhySignUserTag.class);
 360:         example.or().andIn("signUserId", signUserIds).andEqualTo("deleted", 0);
 361:         if (shId != null) {
 362:             example.and().andEqualTo("shId", shId);
 363:         }
 364:         return userTagMapper.selectByExample(example);
 365:     }
```

### [11] role=service depth=3 class=com.shy.db.service.impl.ActivityTagServiceImpl sig=getMinTagId(java.util.List) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L317-L337 incomingBranch=L457 if (userTagMap.containsKey(e))
```java
 317:     private Long getMinTagId(List<Long> tagIds) {
 318:         if (tagIds == null) {
 319:             return 0L;
 320:         }
 321:         tagIds = new ArrayList<>(tagIds);
 322:         tagIds.removeIf(Objects::isNull);
 323:         if (tagIds.isEmpty()) {
 324:             return 0L;
 325:         }
 326:         if (tagIds.size() == 1) {
 327:             return tagIds.get(0);
 328:         }
 329:         ZPExample example = new ZPExample(TkActivityTag.class);
 330:         example.or().andIn("id", tagIds).andEqualTo("deleted", 0);
 331:         List<TkActivityTag> activityTags = tagMapper.selectByExample(example);
 332:         TkActivityTag activityTag = activityTags.stream().min(Comparator.comparing(TkActivityTag::getSortOrder)).orElse(null);
 333:         if (activityTag == null) {
 334:             log.error("=======未找到排序最靠前的tagId:{}", tagIds);
 335:         }
 336:         return activityTag == null ? 0L : activityTag.getId();
 337:     }
```

### [12] role=component depth=3 class=com.shy.db.service.impl.SignUpUserWriteSupport sig=updateById(com.shy.db.entity.XhySignUpUser) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserWriteSupport.java#L32-L39 incomingBranch=L457 if (userTagMap.containsKey(e))
```java
  32:     /**
  33:      * 更新报名人资料：补 updateTime 后按主键选择性更新，返回受影响行数
  34:      * （搬自 SignUpUserBasicServiceImpl#updateById）
  35:      */
  36:     public Integer updateById(XhySignUpUser signUpUser) {
  37:         signUpUser.setUpdateTime(new Date());
  38:         return signUpUserMapper.updateByPrimaryKeySelective(signUpUser);
  39:     }
```

### [13] role=component depth=3 class=com.shy.db.service.impl.SignUpUserWriteSupport sig=clearTagId(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserWriteSupport.java#L41-L46 incomingBranch=L457 else !(userTagMap.containsKey(e))
```java
  41:     /**
  42:      * 清除报名人的标签（搬自 SignUpTagServiceImpl#clearTagId）
  43:      */
  44:     public void clearTagId(Integer shId, Long signUserId) {
  45:         signUpUserMapper.clearTagId(shId, signUserId);
  46:     }
```
