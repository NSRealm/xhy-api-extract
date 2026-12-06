# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::a15b0ee8cba89c0c`
- routeId: `a15b0ee8cba89c0c`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/activitySettingTemplate/{id}/delete`
- resolvedPath: `/admin/activitySettingTemplate/{id}/delete`
- controller: `AdminActivitySettingTemplateController`
- handlerSignature: `com.shy.admin.controller.AdminActivitySettingTemplateController#delete(java.lang.Integer,java.lang.Integer,java.lang.Long,com.shy.common.auth.entity.XhyPrincipal)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminActivitySettingTemplateController.java`
- handlerSummary: 删除活动设置模板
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
  - [param.request-user] @RequestUser 当前登录用户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L20`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestUserResolver.java#L31-L70`、`xhy-common/src/main/java/com/shy/common/annotation/RequestUser.java#L14-L23`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| id | path | java.lang.Integer | True |  |  |
| shId | context | java.lang.Integer | False |  | tenant.shId |
| userId | context | java.lang.Long | False |  | auth.user |
| principal | context | com.shy.common.auth.entity.XhyPrincipal | False |  | auth.loginInfo |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（4 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L575`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L576`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L578`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L575`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L576`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L578`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_activity_setting_template
- tablesWritten: xhy_activity_setting_template, xhy_home_icon

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=DML | table=xhy_activity_setting_template | operation=templateMapper.updateByPrimaryKeySelective(row) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L219 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #2 | kind=read | sqlOp=SELECT | table=xhy_activity_setting_template | operation=templateMapper.selectByExampleLimitOne(buildOwnedExample(id,shId)) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L577 | via=dao-method-heuristic
- #3 | kind=write | sqlOp=DML | table=xhy_home_icon | operation=homeIconMapper.updateByExampleSelective(update,example) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L291 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.notNull | code=447 | status=200 | snippet=AssertUtils.notNull(id,"id") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L575
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.notNull | code=447 | status=200 | snippet=AssertUtils.notNull(shId,"shId") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L576
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(row == null,"模板不存在或无权查看") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L578
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(isBranchAdmin(principal),"仅总会可配置活动模板") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L605

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.ActivitySettingTemplateServiceImpl | method=delete(java.lang.Integer,java.lang.Integer,java.lang.Long,com.shy.common.auth.entity.XhyPrincipal) | evidence=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L211
- tx#2 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.HomeIconServiceImpl | method=deleteToolbarBySubject(java.lang.Integer,java.lang.Integer,java.lang.Long) | evidence=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L280

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_activity_setting_template ← operation=templateMapper.updateByPrimaryKeySelective(row) callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L219
- 表 xhy_home_icon ← operation=homeIconMapper.updateByExampleSelective(update,example) callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L291

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 0 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminActivitySettingTemplateController sig=delete(java.lang.Integer,java.lang.Integer,java.lang.Long,com.shy.common.auth.entity.XhyPrincipal) file=xhy-api/src/main/java/com/shy/admin/controller/AdminActivitySettingTemplateController.java#L93-L99 incomingBranch=None
```java
  93:     @PostMapping("/{id}/delete")
  94:     @Operation(summary = "删除活动设置模板")
  95:     public Object delete(@PathVariable Integer id, @RequestShId Integer shId, @RequestUser Long userId,
  96:                          @LoginInfo XhyPrincipal principal) {
  97:         activitySettingTemplateService.delete(id, shId, userId, principal);
  98:         return ResponseUtil.ok();
  99:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ActivitySettingTemplateServiceImpl sig=delete(java.lang.Integer,java.lang.Integer,java.lang.Long,com.shy.common.auth.entity.XhyPrincipal) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L210-L223 incomingBranch=None
```java
 210:     @Override
 211:     @Transactional(rollbackFor = Exception.class)
 212:     public void delete(Integer id, Integer shId, Long userId, XhyPrincipal principal) {
 213:         XhyActivitySettingTemplate row = getOwned(id, shId);
 214:         // 删除模板只给总会
 215:         assertHqCanConfig(principal);
 216:         row.setDeleted(true);
 217:         row.setUpdateUserId(userId);
 218:         row.setUpdateTime(new Date());
 219:         templateMapper.updateByPrimaryKeySelective(row);
 220:         // 模板删掉后它的工具栏行就没有归属了，一并软删，避免 xhy_home_icon 里留下无主数据
 221:         homeIconService.deleteToolbarBySubject(row.getShId(), HomeIconLocationEnum.ACTIVITY_TEMPLATE_TOOLBAR.getType(),
 222:                 id.longValue());
 223:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ActivitySettingTemplateServiceImpl sig=getOwned(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L574-L580 incomingBranch=None
```java
 574:     private XhyActivitySettingTemplate getOwned(Integer id, Integer shId) {
 575:         AssertUtils.notNull(id, "id");
 576:         AssertUtils.notNull(shId, "shId");
 577:         XhyActivitySettingTemplate row = templateMapper.selectByExampleLimitOne(buildOwnedExample(id, shId));
 578:         AssertUtils.error(row == null, "模板不存在或无权查看");
 579:         return row;
 580:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.ActivitySettingTemplateServiceImpl sig=assertHqCanConfig(com.shy.common.auth.entity.XhyPrincipal) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L603-L606 incomingBranch=None
```java
 603:     /** 模板增删改和管理列表仅总会；分支只能在创建活动时套用 */
 604:     private void assertHqCanConfig(XhyPrincipal principal) {
 605:         AssertUtils.error(isBranchAdmin(principal), "仅总会可配置活动模板");
 606:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.HomeIconServiceImpl sig=deleteToolbarBySubject(java.lang.Integer,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L279-L292 incomingBranch=None
```java
 279:     @Override
 280:     @Transactional(rollbackFor = Exception.class)
 281:     public void deleteToolbarBySubject(Integer shId, Integer location, Long subjectId) {
 282:         // 条件必须带 shId + deleted，软删只命中目标主体这一个工具栏
 283:         ZPExample example = new ZPExample(XhyHomeIcon.class);
 284:         example.and().andEqualTo("shId", shId)
 285:                 .andEqualTo("location", location)
 286:                 .andEqualTo("subjectId", subjectId)
 287:                 .andEqualTo("deleted", 0);
 288:         XhyHomeIcon update = new XhyHomeIcon();
 289:         update.setDeleted(true);
 290:         update.setUpdateTime(new Date());
 291:         homeIconMapper.updateByExampleSelective(update, example);
 292:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.ActivitySettingTemplateServiceImpl sig=buildOwnedExample(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L590-L594 incomingBranch=None
```java
 590:     private ZPExample buildOwnedExample(Integer id, Integer shId) {
 591:         ZPExample example = new ZPExample(XhyActivitySettingTemplate.class);
 592:         example.and().andEqualTo("id", id).andEqualTo("shId", shId).andEqualTo("deleted", false);
 593:         return example;
 594:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.ActivitySettingTemplateServiceImpl sig=isBranchAdmin(com.shy.common.auth.entity.XhyPrincipal) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L624-L627 incomingBranch=None
```java
 624:     private boolean isBranchAdmin(XhyPrincipal principal) {
 625:         Integer adminBranch = principal == null ? null : principal.getAdminBranch();
 626:         return adminBranch != null && adminBranch != 0;
 627:     }
```
