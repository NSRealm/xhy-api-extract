# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::334cd8fa6daeb09b`
- routeId: `334cd8fa6daeb09b`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/commonMenu/config`
- resolvedPath: `/admin/commonMenu/config`
- controller: `AdminCommonMenuController`
- handlerSignature: `com.shy.admin.controller.AdminCommonMenuController#saveConfig(com.shy.db.vo.CommonMenuConfigVo.SaveRequest,java.lang.Integer,com.shy.common.auth.entity.XhyPrincipal)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminCommonMenuController.java`
- handlerSummary: 
- handlerDoc: 全量替换清单；空数组合法，不自动授予任何角色。
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.login-info] @LoginInfo 完整登录主体 XhyPrincipal 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L21`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/LoginInfoResolver.java#L30-L57`、`xhy-common/src/main/java/com/shy/common/annotation/LoginInfo.java#L14-L18`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [tenant.body-sh-id-rewrite] 管理端请求体 TenantShIdBody.shId 登录租户覆盖；evidence: `xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L24-L28`、`xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L24-L86`、`xhy-common/src/main/java/com/shy/common/dto/TenantShIdBody.java#L10-L18`、`xhy-common/src/main/java/com/shy/common/annotation/KeepBodyShId.java#L15-L19`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| request | body | com.shy.db.vo.CommonMenuConfigVo.SaveRequest | True |  |  |
| shId | context | java.lang.Integer | False |  | tenant.shId |
| principal | context | com.shy.common.auth.entity.XhyPrincipal | False |  | auth.loginInfo |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 443 | json | application/json |  |
| 2 | return | 200 | 426 | json | application/json |  |
| 3 | return | 200 | 0 | json | application/json |  |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/ChamberCommonMenuServiceImpl.java#L71`、`xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/ChamberCommonMenuServiceImpl.java#L74`、`xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/ChamberCommonMenuServiceImpl.java#L81`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_global_config, xhy_route, xhy_route_package, zp_chamber
- tablesWritten: xhy_global_config

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=UPDATE | table=xhy_global_config | operation=globalConfigMapper.updateCommonMenuRouteIds(shId,JsonUtils.objectToJson(selected)) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/ChamberCommonMenuServiceImpl.java#L86 | xmlEvidence=xhy-biz/xhy-biz-chamber/src/main/resources/com/shy/db/dao/XhyGlobalConfigMapper.xml#L49-54
- #2 | kind=read | sqlOp=SELECT | table=xhy_global_config | operation=globalConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/ChamberCommonMenuServiceImpl.java#L109 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #3 | kind=read | sqlOp=SELECT | table=xhy_route | operation=routeMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminRouteQueryServiceImpl.java#L39 | via=SelectByExampleMapper.selectByExample
- #4 | kind=read | sqlOp=SELECT | table=xhy_route | operation=routeMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminRouteQueryServiceImpl.java#L60 | via=SelectByExampleMapper.selectByExample
- #5 | kind=read | sqlOp=SELECT | table=zp_chamber | operation=chamberMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L112 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #6 | kind=read | sqlOp=SELECT | table=xhy_route_package | operation=routePackageMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminRouteQueryServiceImpl.java#L87 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L70 if (shId == null || shId <= 0 || routeIds == null) | snippet=new BizException(443,"参数不对") | ev=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/ChamberCommonMenuServiceImpl.java#L71
- #2 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L73 if (routeIds.stream().anyMatch(id -> id == null || id <= 0)) | snippet=new BizException(445,"菜单已不可用，请重新选择") | ev=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/ChamberCommonMenuServiceImpl.java#L74
- #3 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L80 if (!sources.containsKey(id) && !previous.contains(id)) | snippet=new BizException(445,"菜单已不可用，请重新选择") | ev=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/ChamberCommonMenuServiceImpl.java#L81
- #4 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L110 if (config == null || config.getCommonMenuRouteIds() == null) | snippet=new BizException(445,"常用菜单配置异常，请联系管理员核对") | ev=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/ChamberCommonMenuServiceImpl.java#L111

### transactions（事务边界）
- tx#1 annotation=DataSource | src=@DataSource(DataSourceType.WRITE) | classFqn=com.shy.db.service.impl.ChamberCommonMenuServiceImpl | method=saveConfig(java.lang.Integer,java.util.List) | evidence=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/ChamberCommonMenuServiceImpl.java#L67
- tx#2 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.ChamberCommonMenuServiceImpl | method=saveConfig(java.lang.Integer,java.util.List) | evidence=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/ChamberCommonMenuServiceImpl.java#L68

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_global_config ← operation=globalConfigMapper.updateCommonMenuRouteIds(shId,JsonUtils.objectToJson(selected)) callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/ChamberCommonMenuServiceImpl.java#L86

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 0 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminCommonMenuController sig=saveConfig(com.shy.db.vo.CommonMenuConfigVo.SaveRequest,java.lang.Integer,com.shy.common.auth.entity.XhyPrincipal) file=xhy-api/src/main/java/com/shy/admin/controller/AdminCommonMenuController.java#L29-L41 incomingBranch=None
```java
  29:     /** 全量替换清单；空数组合法，不自动授予任何角色。 */
  30:     @PostMapping("/config")
  31:     public Object saveConfig(@RequestBody CommonMenuConfigVo.SaveRequest request, @RequestShId Integer shId,
  32:                              @LoginInfo XhyPrincipal principal) {
  33:         // 保存请求里的 shId 不再作为租户依据，统一使用登录令牌
  34:         if (request == null || request.getRouteIds() == null) {
  35:             return ResponseUtil.badArgument();
  36:         }
  37:         if (!canConfigure(principal)) {
  38:             return ResponseUtil.noResource();
  39:         }
  40:         return ResponseUtil.ok(commonMenuService.saveConfig(shId, request.getRouteIds()));
  41:     }
```

### [2] role=controller depth=1 class=com.shy.admin.controller.AdminCommonMenuController sig=canConfigure(com.shy.common.auth.entity.XhyPrincipal) file=xhy-api/src/main/java/com/shy/admin/controller/AdminCommonMenuController.java#L48-L53 incomingBranch=None
```java
  48:     private boolean canConfigure(XhyPrincipal principal) {
  49:         return principal != null && principal.getPrincipalType() == 1
  50:                 && principal.getShId() != null && principal.getShId() > 0
  51:                 && principal.getAdminBranch() == 0
  52:                 && principal.getIsAdmin() > 1;
  53:     }
```

### [3] role=service depth=1 class=com.shy.db.service.impl.ChamberCommonMenuServiceImpl sig=saveConfig(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/ChamberCommonMenuServiceImpl.java#L66-L91 incomingBranch=None
```java
  66:     @Override
  67:     @DataSource(DataSourceType.WRITE)
  68:     @Transactional(rollbackFor = Exception.class)
  69:     public CommonMenuConfigVo saveConfig(Integer shId, List<Integer> routeIds) {
  70:         if (shId == null || shId <= 0 || routeIds == null) {
  71:             throw new BizException(443, "参数不对");
  72:         }
  73:         if (routeIds.stream().anyMatch(id -> id == null || id <= 0)) {
  74:             throw new BizException(445, "菜单已不可用，请重新选择");
  75:         }
  76:         List<Integer> selected = new ArrayList<>(new LinkedHashSet<>(routeIds));
  77:         List<Integer> previous = selectedIds(shId);
  78:         Map<Integer, XhyRoute> sources = sourceCatalog(shId).sources;
  79:         for (Integer id : selected) {
  80:             if (!sources.containsKey(id) && !previous.contains(id)) {
  81:                 throw new BizException(445, "菜单已不可用，请重新选择");
  82:             }
  83:         }
  84: 
  85:         // 清单只保存原菜单ID，不创建独立权限节点，也不修改角色授权。
  86:         globalConfigMapper.updateCommonMenuRouteIds(shId, JsonUtils.objectToJson(selected));
  87:         CommonMenuConfigVo result = new CommonMenuConfigVo();
  88:         result.setConfigured(true);
  89:         result.setSelectedRouteIds(selected);
  90:         return result;
  91:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.ChamberCommonMenuServiceImpl sig=selectedIds(java.lang.Integer) file=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/ChamberCommonMenuServiceImpl.java#L108-L114 incomingBranch=None
```java
 108:     private List<Integer> selectedIds(Integer shId) {
 109:         XhyGlobalConfig config = globalConfigMapper.selectByPrimaryKey(shId);
 110:         if (config == null || config.getCommonMenuRouteIds() == null) {
 111:             throw new BizException(445, "常用菜单配置异常，请联系管理员核对");
 112:         }
 113:         return new ArrayList<>(config.getCommonMenuRouteIds());
 114:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.ChamberCommonMenuServiceImpl sig=sourceCatalog(java.lang.Integer) file=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/ChamberCommonMenuServiceImpl.java#L116-L133 incomingBranch=None
```java
 116:     private SourceCatalog sourceCatalog(Integer shId) {
 117:         List<XhyRoute> routes = routeQueryService.getRoutesByShId(shId);
 118:         List<Integer> requestedParentIds = routes.stream().map(XhyRoute::getParentId)
 119:                 .filter(id -> id != null && id > 0).distinct().collect(Collectors.toList());
 120:         Map<Integer, XhyRoute> parents = routeQueryService.getRoutesByIds(requestedParentIds).stream()
 121:                 .filter(route -> Objects.equals(route.getParentId(), 0))
 122:                 .filter(route -> Objects.equals(route.getRouteType(), 1) && !Boolean.TRUE.equals(route.getDeleted()))
 123:                 .filter(route -> !AdminRoleRouteRuleSupport.isCommonRoute(route))
 124:                 .collect(Collectors.toMap(XhyRoute::getId, route -> route));
 125:         SourceCatalog catalog = new SourceCatalog(parents);
 126:         for (XhyRoute route : routes) {
 127:             if (Objects.equals(route.getRouteType(), 1) && !Boolean.TRUE.equals(route.getDeleted())
 128:                     && !AdminRoleRouteRuleSupport.isCommonRoute(route) && parents.containsKey(route.getParentId())) {
 129:                 catalog.sources.putIfAbsent(route.getId(), route);
 130:             }
 131:         }
 132:         return catalog;
 133:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.AdminRouteQueryServiceImpl sig=getRoutesByShId(java.lang.Integer) file=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminRouteQueryServiceImpl.java#L42-L47 incomingBranch=None
```java
  42:     @Override
  43:     public List<XhyRoute> getRoutesByShId(Integer shId) {
  44:         return getAvailableRoutesByShId(shId).stream()
  45:                 .filter(route -> !AdminRoleRouteRuleSupport.isCommonRoute(route))
  46:                 .collect(Collectors.toList());
  47:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.AdminRouteQueryServiceImpl sig=getRoutesByIds(java.util.List) file=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminRouteQueryServiceImpl.java#L32-L40 incomingBranch=None
```java
  32:     @Override
  33:     public List<XhyRoute> getRoutesByIds(List<Integer> routeIds) {
  34:         if (routeIds == null || routeIds.isEmpty()) {
  35:             return new ArrayList<>();
  36:         }
  37:         ZPExample example = new ZPExample(XhyRoute.class);
  38:         example.and().andIn("id", routeIds).andEqualTo("deleted", 0);
  39:         return routeMapper.selectByExample(example);
  40:     }
```

### [8] role=component depth=3 class=com.shy.db.service.support.AdminRoleRouteRuleSupport sig=isCommonRoute(com.shy.db.entity.XhyRoute) file=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/support/AdminRoleRouteRuleSupport.java#L28-L36 incomingBranch=None
```java
  28:     /** 旧常用节点仍用于兼容历史客户端，但不再作为可配置或授权的原菜单。 */
  29:     public static boolean isCommonRoute(XhyRoute route) {
  30:         if (route == null) {
  31:             return false;
  32:         }
  33:         String routing = route.getRouting();
  34:         return COMMON_PARENT_PATH.equals(routing)
  35:                 || (routing != null && routing.startsWith(COMMON_PARENT_PATH + "/"));
  36:     }
```

### [9] role=service depth=4 class=com.shy.db.service.impl.AdminRouteQueryServiceImpl sig=getAvailableRoutesByShId(java.lang.Integer) file=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminRouteQueryServiceImpl.java#L49-L65 incomingBranch=None
```java
  49:     private List<XhyRoute> getAvailableRoutesByShId(Integer shId) {
  50:         TkChamber chamber = chamberService.findById(shId);
  51:         List<Integer> packageRouteIds = getRouteIdsByPackageIds(chamber.getPackageIds());
  52:         List<XhyRoute> packageRoutes = getRoutesByIds(packageRouteIds);
  53: 
  54:         ZPExample example = new ZPExample(XhyRoute.class);
  55:         example.or()
  56:                 .andEqualTo("deleted", 0)
  57:                 .andEqualTo("routeType", 1)
  58:                 .andLessThanOrEqualTo("menuLevel", chamber.getProductId());
  59:         example.setOrderByClause("id desc");
  60:         List<XhyRoute> routes = routeMapper.selectByExample(example);
  61:         routes.addAll(packageRoutes);
  62:         return routes.stream()
  63:                 .filter(route -> Objects.equals(route.getRouteType(), 1))
  64:                 .collect(Collectors.toList());
  65:     }
```

### [10] role=service depth=5 class=com.shy.db.service.impl.ChamberServiceImpl sig=findById(java.lang.Integer) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L110-L113 incomingBranch=None
```java
 110:     @Override
 111:     public TkChamber findById(Integer shId) {
 112:         return chamberMapper.selectByPrimaryKey(shId);
 113:     }
```

### [11] role=service depth=5 class=com.shy.db.service.impl.AdminRouteQueryServiceImpl sig=getRouteIdsByPackageIds(java.lang.String) file=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminRouteQueryServiceImpl.java#L80-L93 incomingBranch=None
```java
  80:     private List<Integer> getRouteIdsByPackageIds(String packageIds) {
  81:         if (StringUtils.isBlank(packageIds)) {
  82:             return new ArrayList<>(0);
  83:         }
  84:         List<Integer> ids = Arrays.stream(packageIds.split(",")).map(Integer::parseInt).collect(Collectors.toList());
  85:         ZPExample example = new ZPExample(XhyRoutePackage.class);
  86:         example.or().andIn("id", ids).andEqualTo("deleted", 0);
  87:         List<XhyRoutePackage> routePackages = routePackageMapper.selectByExample(example);
  88:         return routePackages.stream().flatMap(e -> Arrays.stream(e.getRouteIds().split(",")))
  89:                 .filter(StringUtils::isNotBlank)
  90:                 .map(Integer::parseInt)
  91:                 .distinct()
  92:                 .collect(Collectors.toList());
  93:     }
```
