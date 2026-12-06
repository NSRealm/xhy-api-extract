# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::5feb17dd21a5fc0c`
- routeId: `5feb17dd21a5fc0c`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/activity_user/updateUserTag`
- resolvedPath: `/admin/activity_user/updateUserTag`
- controller: `AdminActivityUserController`
- handlerSignature: `com.shy.admin.controller.AdminActivityUserController#updateUserTag(com.shy.db.entity.XhySignUpUser)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityUserController.java`
- handlerSummary: 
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
| record | body | com.shy.db.entity.XhySignUpUser | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_sign_user_tag, zp_activity_tag
- tablesWritten: xhy_sign_user_tag

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=DML | table=xhy_sign_user_tag | operation=userTagMapper.batchInsertSelectiveWithoutGeneratedKeys(addList) | branch=L287 if (!addList.isEmpty()) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L288 | via=dao-method-heuristic
- #2 | kind=write | sqlOp=DML | table=xhy_sign_user_tag | operation=userTagMapper.updateByExampleSelective(tag,example) | branch=L293 if (!deleteIds.isEmpty()) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L299 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #3 | kind=write | sqlOp=DML | table=xhy_sign_user_tag | operation=userTagMapper.updateByExampleSelective(tag,example) | branch=L270 if (tagIds == null || tagIds.isEmpty()) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L351 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #4 | kind=read | sqlOp=SELECT | table=xhy_sign_user_tag | operation=userTagMapper.selectByExample(example) | branch=L270 else !(tagIds == null || tagIds.isEmpty()) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L342 | via=SelectByExampleMapper.selectByExample
- #5 | kind=read | sqlOp=SELECT | table=zp_activity_tag | operation=tagMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L331 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_sign_user_tag ← operation=userTagMapper.batchInsertSelectiveWithoutGeneratedKeys(addList) callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L288；branch=L287 if (!addList.isEmpty())
- 表 xhy_sign_user_tag ← operation=userTagMapper.updateByExampleSelective(tag,example) callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L299；branch=L293 if (!deleteIds.isEmpty())
- 表 xhy_sign_user_tag ← operation=userTagMapper.updateByExampleSelective(tag,example) callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L351；branch=L270 if (tagIds == null || tagIds.isEmpty())

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 4 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminActivityUserController sig=updateUserTag(com.shy.db.entity.XhySignUpUser) file=xhy-api/src/main/java/com/shy/admin/controller/AdminActivityUserController.java#L164-L168 incomingBranch=None
```java
 164:     @PostMapping("/updateUserTag")
 165:     public Object updateUserTag(@Validated(Valid.Update.class) @RequestBody XhySignUpUser record) {
 166:         activityTagService.updateUserTag(record);
 167:         return ResponseUtil.ok();
 168:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ActivityTagServiceImpl sig=updateUserTag(com.shy.db.entity.XhySignUpUser) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L267-L305 incomingBranch=None
```java
 267:     @Override
 268:     public void updateUserTag(XhySignUpUser signUpUser) {
 269:         List<Long> tagIds = signUpUser.getTagIds();
 270:         if (tagIds == null || tagIds.isEmpty()) {
 271:             deleteUserTagBySignUserId(signUpUser.getId());
 272:         } else {
 273:             Date now = new Date();
 274:             List<XhySignUserTag> exist = getSignUserTagBySignUserId(signUpUser.getId());
 275:             Set<Long> existTagIds = exist.stream().map(XhySignUserTag::getTagId).collect(Collectors.toSet());
 276:             //需要新增的标签
 277:             List<XhySignUserTag> addList = tagIds.stream().filter(e -> e != null && !existTagIds.contains(e)).map(e -> {
 278:                 XhySignUserTag tag = new XhySignUserTag();
 279:                 tag.setTagId(e);
 280:                 tag.setShId(signUpUser.getShId());
 281:                 tag.setId(SequenceUtils.getLongSequence());
 282:                 tag.setSignUserId(signUpUser.getId());
 283:                 tag.setCreateTime(now);
 284:                 tag.setUpdateTime(now);
 285:                 return tag;
 286:             }).collect(Collectors.toList());
 287:             if (!addList.isEmpty()) {
 288:                 userTagMapper.batchInsertSelectiveWithoutGeneratedKeys(addList);
 289:             }
 290:             //需要删除的标签
 291:             List<Long> deleteIds = exist.stream().filter(e -> !tagIds.contains(e.getTagId()))
 292:                     .map(XhySignUserTag::getId).collect(Collectors.toList());
 293:             if (!deleteIds.isEmpty()) {
 294:                 ZPExample example = new ZPExample(XhySignUserTag.class);
 295:                 example.and().andIn("id", deleteIds);
 296:                 XhySignUserTag tag = new XhySignUserTag();
 297:                 tag.setDeleted(true);
 298:                 tag.setUpdateTime(now);
 299:                 userTagMapper.updateByExampleSelective(tag, example);
 300:             }
 301:         }
 302:         //冗余排序最靠前的tag
 303:         Long minTagId = getMinTagId(tagIds);
 304:         signUpUser.setTagId(minTagId);
 305:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ActivityTagServiceImpl sig=deleteUserTagBySignUserId(java.lang.Long) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L345-L352 incomingBranch=L270 if (tagIds == null || tagIds.isEmpty())
```java
 345:     private void deleteUserTagBySignUserId(Long signUserId) {
 346:         ZPExample example = new ZPExample(XhySignUserTag.class);
 347:         example.or().andEqualTo("signUserId", signUserId);
 348:         XhySignUserTag tag = new XhySignUserTag();
 349:         tag.setDeleted(true);
 350:         tag.setUpdateTime(new Date());
 351:         userTagMapper.updateByExampleSelective(tag, example);
 352:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.ActivityTagServiceImpl sig=getSignUserTagBySignUserId(java.lang.Long) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L339-L343 incomingBranch=L270 else !(tagIds == null || tagIds.isEmpty())
```java
 339:     private List<XhySignUserTag> getSignUserTagBySignUserId(Long signUserId) {
 340:         ZPExample example = new ZPExample(XhySignUserTag.class);
 341:         example.or().andEqualTo("signUserId", signUserId).andEqualTo("deleted", 0);
 342:         return userTagMapper.selectByExample(example);
 343:     }
```

### [5] role=other depth=2 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=L270 else !(tagIds == null || tagIds.isEmpty())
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

### [6] role=service depth=2 class=com.shy.db.service.impl.ActivityTagServiceImpl sig=getMinTagId(java.util.List) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L317-L337 incomingBranch=None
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

### [7] role=other depth=3 class=com.shy.common.util.SequenceUtils sig=getNowTime() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171 incomingBranch=L270 else !(tagIds == null || tagIds.isEmpty())
```java
 169:     private static long getNowTime() {
 170:         return System.currentTimeMillis();
 171:     }
```

### [8] role=other depth=3 class=com.shy.common.util.SequenceUtils sig=getNextMill() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167 incomingBranch=L110 if (sequence == 0L)
```java
 161:     private static long getNextMill() {
 162:         long mill = getNowTime();
 163:         while (mill <= lastStamp) {
 164:             mill = getNowTime();
 165:         }
 166:         return mill;
 167:     }
```
