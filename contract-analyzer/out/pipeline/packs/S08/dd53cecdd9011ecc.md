# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::dd53cecdd9011ecc`
- routeId: `dd53cecdd9011ecc`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/homeIcon/create`
- resolvedPath: `/admin/homeIcon/create`
- controller: `AdminHomeIconController`
- handlerSignature: `com.shy.admin.controller.AdminHomeIconController#create(com.shy.db.dto.HomeIconDto)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminHomeIconController.java`
- handlerSummary: 创建工具栏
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
| homeIcon | body | com.shy.db.dto.HomeIconDto | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（2 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L122`、`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L128`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_home_icon
- tablesWritten: xhy_home_icon

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=UPDATE | table=xhy_home_icon | operation=homeIconMapper.updateSortByAdd(homeIcon.getShId(),homeIcon.getSortOrder(),homeIcon.getLocation(),homeIcon.getSubjectId()) | branch=L100 else !(homeIcon.getSortOrder() == null) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L103 | xmlEvidence=xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyHomeIconMapper.xml#L28-38 | dynamicTags=if
- #2 | kind=write | sqlOp=DML | table=xhy_home_icon | operation=homeIconMapper.insertSelective(icon) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L106 | via=InsertSelectiveMapper.insertSelective
- #3 | kind=read | sqlOp=SELECT | table=xhy_home_icon | operation=homeIconMapper.getMaxSort(shId,location,subjectId) | branch=L100 if (homeIcon.getSortOrder() == null) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L376 | xmlEvidence=xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyHomeIconMapper.xml#L50-60 | dynamicTags=if

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L121 if (subjectToolbar && subjectId == null) | snippet=new ValidateException("主体id不能为空！") | ev=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L122
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L126 if (HomeIconLocationEnum.ACTIVITY_TEMPLATE_TOOLBAR.getType().equals(location) && isToolbarContainerType(...) | snippet=new ValidateException("活动模板工具栏不支持收纳盒/小程序盒子！") | ev=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L128

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.HomeIconServiceImpl | method=create(com.shy.db.dto.HomeIconDto) | evidence=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L91

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_home_icon ← operation=homeIconMapper.updateSortByAdd(homeIcon.getShId(),homeIcon.getSortOrder(),homeIcon.getLocation(),homeIcon.getSubjectId()) callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L103；branch=L100 else !(homeIcon.getSortOrder() == null)
- 表 xhy_home_icon ← operation=homeIconMapper.insertSelective(icon) callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L106

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 2 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminHomeIconController sig=create(com.shy.db.dto.HomeIconDto) file=xhy-api/src/main/java/com/shy/admin/controller/AdminHomeIconController.java#L76-L81 incomingBranch=None
```java
  76:     @PostMapping("/create")
  77:     @Operation(summary = "创建工具栏")
  78:     public Object create(@RequestBody HomeIconDto homeIcon) {
  79:         homeIconService.create(homeIcon);
  80:         return ResponseUtil.ok();
  81:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.HomeIconServiceImpl sig=create(com.shy.db.dto.HomeIconDto) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L90-L108 incomingBranch=None
```java
  90:     @Override
  91:     @Transactional(rollbackFor = Exception.class)
  92:     public void create(HomeIconDto homeIcon) {
  93:         XhyHomeIcon icon = new XhyHomeIcon();
  94:         BeanUtils.copyProperties(homeIcon, icon);
  95:         icon.setCreateTime(new Date());
  96:         icon.setUpdateTime(new Date());
  97: 
  98:         checkHomeIcon(icon.getLocation(), icon.getSubjectId(), icon.getTypeName());
  99: 
 100:         if (homeIcon.getSortOrder() == null) {
 101:             homeIcon.setSortOrder(getMaxSort(homeIcon.getShId(), homeIcon.getLocation(), homeIcon.getSubjectId()));
 102:         } else {
 103:             homeIconMapper.updateSortByAdd(homeIcon.getShId(), homeIcon.getSortOrder(), homeIcon.getLocation(),
 104:                     homeIcon.getSubjectId());
 105:         }
 106:         homeIconMapper.insertSelective(icon);
 107: 
 108:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.HomeIconServiceImpl sig=checkHomeIcon(java.lang.Integer,java.lang.Long,java.lang.String) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L110-L130 incomingBranch=None
```java
 110:     /**
 111:      * 简单校验 homeIcon 的属性
 112:      *
 113:      * @param location  1 首页， 2 我的页面， 3 活动的工具栏， 8 活动模板工具栏，其余为收纳盒的id
 114:      * @param subjectId 主体id
 115:      * @param typeName  链接类型，模板工具栏不允许的类型在这里挡掉
 116:      */
 117:     private void checkHomeIcon(Integer location, Long subjectId, String typeName) {
 118:         // 3/8 是「某个主体的工具栏」（活动、活动模板），没有主体 id 就是无主数据，直接拒绝
 119:         boolean subjectToolbar = HomeIconLocationEnum.ACTIVITY_TOOLBAR.getType().equals(location)
 120:                 || HomeIconLocationEnum.ACTIVITY_TEMPLATE_TOOLBAR.getType().equals(location);
 121:         if (subjectToolbar && subjectId == null) {
 122:             throw new ValidateException("主体id不能为空！");
 123:         }
 124:         // 模板工具栏不允许容器类项（收纳盒/小程序盒子）：内容不挂在工具栏行上，复制到活动只会剩下空容器
 125:         // （前端已从可选类型里去掉，这里挡住直接调接口的情况）
 126:         if (HomeIconLocationEnum.ACTIVITY_TEMPLATE_TOOLBAR.getType().equals(location)
 127:                 && isToolbarContainerType(typeName)) {
 128:             throw new ValidateException("活动模板工具栏不支持收纳盒/小程序盒子！");
 129:         }
 130:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.HomeIconServiceImpl sig=getMaxSort(java.lang.Integer,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L375-L377 incomingBranch=L100 if (homeIcon.getSortOrder() == null)
```java
 375:     private Integer getMaxSort(Integer shId, Integer location, Long subjectId) {
 376:         return homeIconMapper.getMaxSort(shId, location, subjectId);
 377:     }
```

### [5] role=service depth=3 class=com.shy.db.service.impl.HomeIconServiceImpl sig=isToolbarContainerType(java.lang.String) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L294-L302 incomingBranch=None
```java
 294:     /**
 295:      * 工具栏里的「容器类」项：内容并不在工具栏行本身上——
 296:      * 收纳盒（utilBox）的内容是 location=盒id 的另一组工具栏行，
 297:      * 小程序盒子（minaBox）的内容在 zp_mina_box 里按 iconId 挂。只复制容器行会得到空容器。
 298:      */
 299:     private boolean isToolbarContainerType(String typeName) {
 300:         return HomeIconEnum.UTIL_BOX.getTypeName().equals(typeName)
 301:                 || HomeIconEnum.MINA_BOX.getTypeName().equals(typeName);
 302:     }
```
