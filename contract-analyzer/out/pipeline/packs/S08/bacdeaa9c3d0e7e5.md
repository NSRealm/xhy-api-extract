# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::bacdeaa9c3d0e7e5`
- routeId: `bacdeaa9c3d0e7e5`
- service: `xhy-api`
- complexity: `SIMPLE_CRUD`
- methods: POST
- declaredPath: `/admin/homeIcon/boxCategory/create`
- resolvedPath: `/admin/homeIcon/boxCategory/create`
- controller: `AdminHomeIconController`
- handlerSignature: `com.shy.admin.controller.AdminHomeIconController#createMinaBox(com.shy.db.entity.ZpMinaBoxCategory)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminHomeIconController.java`
- handlerSummary: 创建收纳盒分类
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
| category | body | com.shy.db.entity.ZpMinaBoxCategory | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: （空）
- tablesWritten: zp_mina_box_category

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=DML | table=zp_mina_box_category | operation=categoryMapper.insertSelective(category) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/MinaBoxServiceImpl.java#L122 | via=InsertSelectiveMapper.insertSelective

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
（无业务异常）

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 zp_mina_box_category ← operation=categoryMapper.insertSelective(category) callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/MinaBoxServiceImpl.java#L122

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 0 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminHomeIconController sig=createMinaBox(com.shy.db.entity.ZpMinaBoxCategory) file=xhy-api/src/main/java/com/shy/admin/controller/AdminHomeIconController.java#L135-L140 incomingBranch=None
```java
 135:     @PostMapping("boxCategory/create")
 136:     @Operation(summary = "创建收纳盒分类")
 137:     public Object createMinaBox(@RequestBody @Validated(Valid.Create.class) ZpMinaBoxCategory category) {
 138:         minaBoxService.createBoxCategory(category);
 139:         return ResponseUtil.ok();
 140:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.MinaBoxServiceImpl sig=createBoxCategory(com.shy.db.entity.ZpMinaBoxCategory) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/MinaBoxServiceImpl.java#L118-L123 incomingBranch=None
```java
 118:     @Override
 119:     public void createBoxCategory(ZpMinaBoxCategory category) {
 120:         category.setCreateTime(new Date());
 121:         category.setUpdateTime(new Date());
 122:         categoryMapper.insertSelective(category);
 123:     }
```
