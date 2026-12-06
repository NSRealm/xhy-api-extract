# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::abab2adbd1c9ebb5`
- routeId: `abab2adbd1c9ebb5`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/expertApplyType/add`
- resolvedPath: `/admin/expertApplyType/add`
- controller: `AdminExpertApplyTypeController`
- handlerSignature: `com.shy.admin.controller.AdminExpertApplyTypeController#add(com.shy.common.auth.entity.XhyPrincipal,com.shy.db.entity.XhyExpertApplyType)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminExpertApplyTypeController.java`
- handlerSummary: 新增专家类型（关联一个人员类型）
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.login-info] @LoginInfo 完整登录主体 XhyPrincipal 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L21`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/LoginInfoResolver.java#L30-L57`、`xhy-common/src/main/java/com/shy/common/annotation/LoginInfo.java#L14-L18`
  - [tenant.body-sh-id-rewrite] 管理端请求体 TenantShIdBody.shId 登录租户覆盖；evidence: `xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L24-L28`、`xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L24-L86`、`xhy-common/src/main/java/com/shy/common/dto/TenantShIdBody.java#L10-L18`、`xhy-common/src/main/java/com/shy/common/annotation/KeepBodyShId.java#L15-L19`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| principal | context | com.shy.common.auth.entity.XhyPrincipal | False |  | auth.loginInfo |
| applyType | body | com.shy.db.entity.XhyExpertApplyType | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 3 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（6 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L92`、`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L97`、`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L101`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L92`、`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L97`、`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L101`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_actor_type, xhy_expert_apply_type
- tablesWritten: xhy_expert_apply_type

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=DML | table=xhy_expert_apply_type | operation=expertApplyTypeMapper.insertSelective(applyType) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L116 | via=InsertSelectiveMapper.insertSelective
- #2 | kind=read | sqlOp=SELECT | table=xhy_expert_apply_type | operation=expertApplyTypeMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L359 | via=SelectByExampleMapper.selectByExample
- #3 | kind=read | sqlOp=SELECT | table=xhy_actor_type | operation=actorTypeMapper.selectByPrimaryKey(typeId) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeServiceImpl.java#L77 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(StringUtils.isBlank(typeName),"请填写专家类型名称") | ev=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L92
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(duplicated,"该人员类型已存在专家类型，请勿重复添加！") | ev=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L97
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(nameDuplicated,"该专家类型名称已存在，请换一个名称！") | ev=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L101
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(actorTypeId == null || DEFAULT_ACTOR_TYPE_ID.equals(actorTypeId),"请选择人员类型") | ev=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L345
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(actorType == null || !Objects.equals(shId,actorType.getShId()),"人员类型不存在！") | ev=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L347
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(!Objects.equals(1,actorType.getSubjectType()),"只能关联人员类型！") | ev=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L348

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.ExpertApplyTypeServiceImpl | method=add(java.lang.Integer,java.lang.String,java.lang.Long) | evidence=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L90

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_expert_apply_type ← operation=expertApplyTypeMapper.insertSelective(applyType) callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L116

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 0 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminExpertApplyTypeController sig=add(com.shy.common.auth.entity.XhyPrincipal,com.shy.db.entity.XhyExpertApplyType) file=xhy-api/src/main/java/com/shy/admin/controller/AdminExpertApplyTypeController.java#L34-L39 incomingBranch=None
```java
  34:     @PostMapping("add")
  35:     @Operation(summary = "新增专家类型（关联一个人员类型）")
  36:     public Object add(@LoginInfo XhyPrincipal principal, @RequestBody XhyExpertApplyType applyType) {
  37:         return ResponseUtil.ok(expertApplyTypeService.add(principal.getShId(),
  38:                 applyType.getTypeName(), applyType.getActorTypeId()));
  39:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ExpertApplyTypeServiceImpl sig=add(java.lang.Integer,java.lang.String,java.lang.Long) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L89-L118 incomingBranch=None
```java
  89:     @Override
  90:     @Transactional(rollbackFor = Exception.class)
  91:     public Long add(Integer shId, String typeName, Long actorTypeId) {
  92:         AssertUtils.error(StringUtils.isBlank(typeName), "请填写专家类型名称");
  93:         checkActorType(shId, actorTypeId);
  94: 
  95:         List<XhyExpertApplyType> exists = selectList(shId, null);
  96:         boolean duplicated = exists.stream().anyMatch(e -> Objects.equals(actorTypeId, e.getActorTypeId()));
  97:         AssertUtils.error(duplicated, "该人员类型已存在专家类型，请勿重复添加！");
  98:         // 名称也要求唯一：导入是按"类型名称"匹配的，重名会让同一行数据对不准类型
  99:         String trimmedName = typeName.trim();
 100:         boolean nameDuplicated = exists.stream().anyMatch(e -> Objects.equals(trimmedName, e.getTypeName()));
 101:         AssertUtils.error(nameDuplicated, "该专家类型名称已存在，请换一个名称！");
 102: 
 103:         XhyExpertApplyType applyType = new XhyExpertApplyType();
 104:         applyType.setShId(shId);
 105:         applyType.setActorTypeId(actorTypeId);
 106:         applyType.setTypeName(trimmedName);
 107:         applyType.setEnable(true);
 108:         // 排序号取当前最大 + 1：新增的类型排在最后，默认类型恒为最小
 109:         applyType.setSortOrder(exists.stream()
 110:                 .map(XhyExpertApplyType::getSortOrder)
 111:                 .filter(Objects::nonNull)
 112:                 .max(Integer::compareTo).orElse(0) + 1);
 113:         applyType.setDeleted(false);
 114:         applyType.setCreateTime(new Date());
 115:         applyType.setUpdateTime(new Date());
 116:         expertApplyTypeMapper.insertSelective(applyType);
 117:         return applyType.getId();
 118:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ExpertApplyTypeServiceImpl sig=checkActorType(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L341-L349 incomingBranch=None
```java
 341:     /**
 342:      * 校验待关联的人员类型：必须存在、属于该协会、且是人员类型（单位类型不能作为专家类型）。
 343:      */
 344:     private void checkActorType(Integer shId, Long actorTypeId) {
 345:         AssertUtils.error(actorTypeId == null || DEFAULT_ACTOR_TYPE_ID.equals(actorTypeId), "请选择人员类型");
 346:         XhyActorType actorType = actorTypeService.getById(actorTypeId);
 347:         AssertUtils.error(actorType == null || !Objects.equals(shId, actorType.getShId()), "人员类型不存在！");
 348:         AssertUtils.error(!Objects.equals(1, actorType.getSubjectType()), "只能关联人员类型！");
 349:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.ExpertApplyTypeServiceImpl sig=selectList(java.lang.Integer,java.lang.Boolean) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L351-L361 incomingBranch=None
```java
 351:     private List<XhyExpertApplyType> selectList(Integer shId, Boolean enable) {
 352:         ZPExample example = new ZPExample(XhyExpertApplyType.class);
 353:         Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
 354:         if (enable != null) {
 355:             criteria.andEqualTo("enable", enable);
 356:         }
 357:         // 默认类型恒排最前，其余按排序号
 358:         example.setOrderByClause("sort_order asc, id asc");
 359:         List<XhyExpertApplyType> list = expertApplyTypeMapper.selectByExample(example);
 360:         return list == null ? new ArrayList<>(0) : list;
 361:     }
```

### [5] role=service depth=3 class=com.shy.db.service.impl.ActorTypeServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeServiceImpl.java#L72-L80 incomingBranch=None
```java
  72:     @Override
  73:     public XhyActorType getById(Long typeId) {
  74:         if (typeId == null) {
  75:             return null;
  76:         }
  77:         XhyActorType dbType = actorTypeMapper.selectByPrimaryKey(typeId);
  78:         // 已软删视为不存在：软删行只用于"再开启时恢复"，不作为可用类型返回
  79:         return dbType == null || Boolean.TRUE.equals(dbType.getDeleted()) ? null : dbType;
  80:     }
```
