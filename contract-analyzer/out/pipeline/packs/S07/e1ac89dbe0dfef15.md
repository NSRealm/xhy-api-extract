# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::e1ac89dbe0dfef15`
- routeId: `e1ac89dbe0dfef15`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/banquet/updateTable`
- resolvedPath: `/admin/banquet/updateTable`
- controller: `AdminActivityBanquetController`
- handlerSignature: `com.shy.admin.controller.AdminActivityBanquetController#updateGroup(java.lang.Integer,com.shy.db.entity.ZpActivityResourceGroup)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java`
- handlerSummary: 修改资源组类型/人数
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [tenant.body-sh-id-rewrite] 管理端请求体 TenantShIdBody.shId 登录租户覆盖；evidence: `xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L24-L28`、`xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L24-L86`、`xhy-common/src/main/java/com/shy/common/dto/TenantShIdBody.java#L10-L18`、`xhy-common/src/main/java/com/shy/common/annotation/KeepBodyShId.java#L15-L19`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | context | java.lang.Integer | False |  | tenant.shId |
| group | body | com.shy.db.entity.ZpActivityResourceGroup | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 443 | json | application/json |  |
| 2 | return | 200 | 0 | json | application/json |  |
| 3 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（4 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java#L268`、`xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java#L283`、`xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java#L260`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java#L268`、`xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java#L283`、`xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java#L260`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_activity, xhy_member, xhy_sign_up_user, xhy_sign_user_tag, zp_activity_resource, zp_activity_resource_group, zp_activity_resource_user, zp_activity_tag
- tablesWritten: zp_activity_resource_group, zp_activity_resource_user

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=DML | table=zp_activity_resource_group | operation=resourceGroupMapper.updateByPrimaryKeySelective(group) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L412 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #2 | kind=write | sqlOp=UPDATE | table=zp_activity_resource_group | operation=resourceGroupMapper.updateSortByActivityId(group.getActivityId(),group.getSortOrder(),group.getResourceId()) | branch=L413 if (group.getDeleted() != null && group.getDeleted()) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L422 | xmlEvidence=xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/ZpActivityResourceGroupMapper.xml#L23-25
- #3 | kind=read | sqlOp=SELECT | table=zp_activity_resource_group | operation=resourceGroupMapper.selectByPrimaryKeyWithTenant(groupId,shId) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L625 | via=dao-method-heuristic
- #4 | kind=read | sqlOp=SELECT | table=xhy_activity | operation=activityMapper.selectByPrimaryKeyWithTenant(activityId,shId) | branch=L126 if (group.getActivityId() != null) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L892 | via=dao-method-heuristic
- #5 | kind=read | sqlOp=SELECT | table=zp_activity_resource | operation=activityResourceMapper.selectByPrimaryKeyWithTenant(resourceId,shId) | branch=L129 if (group.getResourceId() != null) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L617 | via=dao-method-heuristic
- #6 | kind=read | sqlOp=SELECT | table=zp_activity_resource_user | operation=resourceUserMapper.selectCount(record) | branch=L406 if (group.getSeatNum() != null) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L441 | via=SelectCountMapper.selectCount
- #7 | kind=read | sqlOp=SELECT | table=zp_activity_resource | operation=activityResourceMapper.selectByPrimaryKey(resourceId) | branch=L413 if (group.getDeleted() != null && group.getDeleted()) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L1060 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #8 | kind=read | sqlOp=SELECT | table=zp_activity_resource_user | operation=resourceUserMapper.getBanquetUsersByGroupId(groupId) | branch=L413 if (group.getDeleted() != null && group.getDeleted()) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L1061 | xmlEvidence=xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/ZpActivityResourceUserMapper.xml#L59-83
- #9 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=resourceUserMapper.getBanquetUsersByGroupId(groupId) | branch=L413 if (group.getDeleted() != null && group.getDeleted()) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L1061 | xmlEvidence=xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/ZpActivityResourceUserMapper.xml#L59-83
- #10 | kind=read | sqlOp=SELECT | table=xhy_member | operation=resourceUserMapper.getBanquetUsersByGroupId(groupId) | branch=L413 if (group.getDeleted() != null && group.getDeleted()) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L1061 | xmlEvidence=xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/ZpActivityResourceUserMapper.xml#L59-83
- #11 | kind=write | sqlOp=DML | table=zp_activity_resource_user | operation=resourceUserMapper.deleteByExample(example) | branch=L417 if (userList != null && userList.size() > 0) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L434 | via=DeleteByExampleMapper.deleteByExample
- #12 | kind=read | sqlOp=SELECT | table=zp_activity_tag | operation=tagMapper.selectByExample(example) | branch=L413 if (group.getDeleted() != null && group.getDeleted()) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L314 | via=SelectByExampleMapper.selectByExample
- #13 | kind=read | sqlOp=SELECT | table=xhy_sign_user_tag | operation=userTagMapper.selectByExample(example) | branch=L413 if (group.getDeleted() != null && group.getDeleted()) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L364 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L267 if (group == null) | snippet=new ValidateException("资源组不存在！") | ev=xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java#L268
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L282 if (activityService.getByIdAndShId(activityId,shId) == null) | snippet=new ValidateException("活动不存在！") | ev=xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java#L283
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L259 if (resource == null) | snippet=new ValidateException("资源不存在！") | ev=xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java#L260
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L408 if (group.getSeatNum() < seat) | snippet=new ValidateException("已分配人数大于此次修改的容客数！") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L409

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.ActivityResourceServiceImpl | method=updateGroup(com.shy.db.entity.ZpActivityResourceGroup) | evidence=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L404

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 zp_activity_resource_group ← operation=resourceGroupMapper.updateByPrimaryKeySelective(group) callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L412
- 表 zp_activity_resource_group ← operation=resourceGroupMapper.updateSortByActivityId(group.getActivityId(),group.getSortOrder(),group.getResourceId()) callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L422；branch=L413 if (group.getDeleted() != null && group.getDeleted())
- 表 zp_activity_resource_user ← operation=resourceUserMapper.deleteByExample(example) callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L434；branch=L417 if (userList != null && userList.size() > 0)

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 11 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminActivityBanquetController sig=updateGroup(java.lang.Integer,com.shy.db.entity.ZpActivityResourceGroup) file=xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java#L119-L135 incomingBranch=None
```java
 119:     @PostMapping("updateTable")
 120:     @Operation(summary="修改资源组类型/人数")
 121:     public Object updateGroup(@RequestShId Integer shId, @RequestBody ZpActivityResourceGroup group) {
 122:         if (group.getId() == null) {
 123:             return ResponseUtil.badArgument();
 124:         }
 125:         requireGroup(group.getId(), shId);
 126:         if (group.getActivityId() != null) {
 127:             requireActivity(group.getActivityId(), shId);
 128:         }
 129:         if (group.getResourceId() != null) {
 130:             requireResource(group.getResourceId(), shId);
 131:         }
 132:         group.setShId(shId);
 133:         activityResourceService.updateGroup(group);
 134:         return ResponseUtil.ok();
 135:     }
```

### [2] role=controller depth=1 class=com.shy.admin.controller.AdminActivityBanquetController sig=requireGroup(java.lang.Integer,java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java#L265-L271 incomingBranch=None
```java
 265:     private ZpActivityResourceGroup requireGroup(Integer groupId, Integer shId) {
 266:         ZpActivityResourceGroup group = activityResourceService.getResourceGroupById(groupId, shId);
 267:         if (group == null) {
 268:             throw new ValidateException("资源组不存在！");
 269:         }
 270:         return group;
 271:     }
```

### [3] role=controller depth=1 class=com.shy.admin.controller.AdminActivityBanquetController sig=requireActivity(java.lang.Integer,java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java#L281-L285 incomingBranch=L126 if (group.getActivityId() != null)
```java
 281:     private void requireActivity(Integer activityId, Integer shId) {
 282:         if (activityService.getByIdAndShId(activityId, shId) == null) {
 283:             throw new ValidateException("活动不存在！");
 284:         }
 285:     }
```

### [4] role=controller depth=1 class=com.shy.admin.controller.AdminActivityBanquetController sig=requireResource(java.lang.Integer,java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java#L254-L263 incomingBranch=L129 if (group.getResourceId() != null)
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

### [5] role=service depth=1 class=com.shy.db.service.impl.ActivityResourceServiceImpl sig=updateGroup(com.shy.db.entity.ZpActivityResourceGroup) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L403-L424 incomingBranch=None
```java
 403:     @Override
 404:     @Transactional(rollbackFor = Exception.class)
 405:     public void updateGroup(ZpActivityResourceGroup group) {
 406:         if (group.getSeatNum() != null) {
 407:             int seat = getUserCountByGroupId(group.getId());
 408:             if (group.getSeatNum() < seat) {
 409:                 throw new ValidateException("已分配人数大于此次修改的容客数！");
 410:             }
 411:         }
 412:         resourceGroupMapper.updateByPrimaryKeySelective(group);
 413:         if (group.getDeleted() != null && group.getDeleted()) {
 414:             List<ZpActivityResourceUser> userList = getUsersByGroupId(group.getId(), group.getResourceId());
 415: 
 416:             // 删除资源组 移除资源组中的用户
 417:             if (userList != null && userList.size() > 0) {
 418:                 List<Long> deletedIds = userList.stream().map(ZpActivityResourceUser::getId).collect(Collectors.toList());
 419:                 deleteResourceUsers(deletedIds);
 420:             }
 421: 
 422:             resourceGroupMapper.updateSortByActivityId(group.getActivityId(), group.getSortOrder(), group.getResourceId());
 423:         }
 424:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.ActivityResourceServiceImpl sig=getResourceGroupById(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L620-L626 incomingBranch=None
```java
 620:     @Override
 621:     public ZpActivityResourceGroup getResourceGroupById(Integer groupId, Integer shId) {
 622:         if (groupId == null || shId == null) {
 623:             return null;
 624:         }
 625:         return resourceGroupMapper.selectByPrimaryKeyWithTenant(groupId, shId);
 626:     }
```

### [7] role=service depth=2 class=com.shy.db.service.impl.ActivityServiceImpl sig=getByIdAndShId(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L887-L893 incomingBranch=L126 if (group.getActivityId() != null)
```java
 887:     @Override
 888:     public XhyActivity getByIdAndShId(Integer activityId, Integer shId) {
 889:         if (activityId == null || shId == null) {
 890:             return null;
 891:         }
 892:         return activityMapper.selectByPrimaryKeyWithTenant(activityId, shId);
 893:     }
```

### [8] role=service depth=2 class=com.shy.db.service.impl.ActivityResourceServiceImpl sig=getResourceById(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L611-L618 incomingBranch=L129 if (group.getResourceId() != null)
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

### [9] role=service depth=2 class=com.shy.db.service.impl.ActivityResourceServiceImpl sig=getUserCountByGroupId(java.lang.Integer) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L437-L442 incomingBranch=L406 if (group.getSeatNum() != null)
```java
 437:     private int getUserCountByGroupId(Integer groupId) {
 438:         ZpActivityResourceUser record = new ZpActivityResourceUser();
 439:         record.setGroupId(groupId);
 440:         record.setDeleted(false);
 441:         return resourceUserMapper.selectCount(record);
 442:     }
```

### [10] role=service depth=2 class=com.shy.db.service.impl.ActivityResourceServiceImpl sig=getUsersByGroupId(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L1059-L1072 incomingBranch=L413 if (group.getDeleted() != null && group.getDeleted())
```java
1059:     private List<ZpActivityResourceUser> getUsersByGroupId(Integer groupId, Integer resourceId) {
1060:         ZpActivityResource resource = activityResourceMapper.selectByPrimaryKey(resourceId);
1061:         List<ZpActivityResourceUser> list = resourceUserMapper.getBanquetUsersByGroupId(groupId);
1062:         //如果自动生成组号，将序号赋值给组号
1063:         if (resource.getAutoGroupNo()) {
1064:             list.forEach(e -> {
1065:                 if (StringUtils.isBlank(e.getGroupNo())) {
1066:                     e.setGroupNo(e.getSortOrder().toString());
1067:                 }
1068:             });
1069:         }
1070:         activityTagService.setTagInfo(list);
1071:         return list;
1072:     }
```

### [11] role=service depth=2 class=com.shy.db.service.impl.ActivityResourceServiceImpl sig=deleteResourceUsers(java.util.List) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L426-L435 incomingBranch=L417 if (userList != null && userList.size() > 0)
```java
 426:     /**
 427:      * 删除分配资源的用户记录
 428:      *
 429:      * @param ids 要删除的资源用户的id
 430:      */
 431:     private void deleteResourceUsers(List<Long> ids) {
 432:         ZPExample example = new ZPExample(ZpActivityResourceUser.class);
 433:         example.and().andIn("id", ids);
 434:         resourceUserMapper.deleteByExample(example);
 435:     }
```

### [12] role=service depth=3 class=com.shy.db.service.impl.ActivityTagServiceImpl sig=setTagInfo(java.util.List) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L237-L265 incomingBranch=L413 if (group.getDeleted() != null && group.getDeleted())
```java
 237:     @Override
 238:     public void setTagInfo(List<? extends TagInfoInclude> list) {
 239:         List<Long> signUserIds = list.stream().map(TagInfoInclude::selfSignUserId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
 240:         if (signUserIds.isEmpty()) {
 241:             return;
 242:         }
 243:         List<XhySignUserTag> userTagList = getSignUserTagBySignUserIds(signUserIds);
 244:         List<Long> tagIds = userTagList.stream().map(XhySignUserTag::getTagId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
 245: 
 246:         Map<Long, TkActivityTag> tagMap = getByIds(tagIds);
 247:         TkActivityTag defaultTag = new TkActivityTag();
 248:         defaultTag.setTagName("");
 249:         defaultTag.setSortOrder(Constants.MEMBER_DEFAULT_SORT_VAL);
 250: 
 251:         Map<Long, List<Long>> userTagIds = userTagList.stream().filter(e -> e.getTagId() != null)
 252:                 .collect(Collectors.groupingBy(XhySignUserTag::getSignUserId, Collectors.
 253:                         mapping(XhySignUserTag::getTagId, Collectors.toList())));
 254: 
 255:         list.forEach(e -> {
 256:             List<Long> tagId = userTagIds.get(e.selfSignUserId());
 257:             e.putTagIds(tagId);
 258:             if (tagId == null) {
 259:                 e.putTagName(defaultTag.getTagName());
 260:             } else {
 261:                 e.putTagName(tagId.stream().sorted(Comparator.comparing(t -> tagMap.getOrDefault(t, defaultTag).getSortOrder()))
 262:                         .map(t -> tagMap.getOrDefault(t, defaultTag).getTagName()).collect(Collectors.joining(",")));
 263:             }
 264:         });
 265:     }
```

### [13] role=service depth=4 class=com.shy.db.service.impl.ActivityTagServiceImpl sig=getSignUserTagBySignUserIds(java.util.List) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L354-L356 incomingBranch=L413 if (group.getDeleted() != null && group.getDeleted())
```java
 354:     private List<XhySignUserTag> getSignUserTagBySignUserIds(List<Long> signUserIds) {
 355:         return getSignUserTagBySignUserIds(null, signUserIds);
 356:     }
```

### [14] role=service depth=4 class=com.shy.db.service.impl.ActivityTagServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L307-L315 incomingBranch=L413 if (group.getDeleted() != null && group.getDeleted())
```java
 307:     @Override
 308:     public Map<Long, TkActivityTag> getByIds(List<Long> tagIds) {
 309:         if (tagIds.isEmpty()) {
 310:             return new HashMap<>(0);
 311:         }
 312:         ZPExample example = new ZPExample(TkActivityTag.class);
 313:         example.or().andIn("id", tagIds).andEqualTo("deleted", 0);
 314:         return tagMapper.selectByExample(example).stream().collect(Collectors.toMap(TkActivityTag::getId, e -> e));
 315:     }
```

### [15] role=other depth=4 class=com.shy.db.spi.activity.TagInfoInclude sig=selfSignUserId() file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/TagInfoInclude.java#L12-L12 incomingBranch=L413 if (group.getDeleted() != null && group.getDeleted())
```java
  12:     Long selfSignUserId();
```

### [16] role=other depth=4 class=com.shy.db.spi.activity.TagInfoInclude sig=putTagIds(java.util.List) file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/TagInfoInclude.java#L14-L14 incomingBranch=L413 if (group.getDeleted() != null && group.getDeleted())
```java
  14:     default void putTagIds(List<Long> tagIds){}
```

### [17] role=other depth=4 class=com.shy.db.spi.activity.TagInfoInclude sig=putTagName(java.lang.String) file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/TagInfoInclude.java#L16-L16 incomingBranch=L258 if (tagId == null)
```java
  16:     void putTagName(String tagName);
```

### [18] role=service depth=5 class=com.shy.db.service.impl.ActivityTagServiceImpl sig=getSignUserTagBySignUserIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L358-L365 incomingBranch=L413 if (group.getDeleted() != null && group.getDeleted())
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
