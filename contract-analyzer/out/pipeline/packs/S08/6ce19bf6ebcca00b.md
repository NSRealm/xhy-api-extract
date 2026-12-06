# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::6ce19bf6ebcca00b`
- routeId: `6ce19bf6ebcca00b`
- service: `xhy-api`
- complexity: `BRANCHED`
- methods: POST
- declaredPath: `/admin/invoiceAgency/saveSetting`
- resolvedPath: `/admin/invoiceAgency/saveSetting`
- controller: `AdminInvoiceAgencyController`
- handlerSignature: `com.shy.admin.controller.AdminInvoiceAgencyController#saveSetting(com.shy.db.entity.XhyInvoiceAgencySetting)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminInvoiceAgencyController.java`
- handlerSummary: 保存开票设置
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
| agencySetting | body | com.shy.db.entity.XhyInvoiceAgencySetting | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（1 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L483`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_invoice_agency_setting
- tablesWritten: xhy_invoice_agency_setting

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=DML | table=xhy_invoice_agency_setting | operation=settingMapper.insertSelective(agencySetting) | branch=L485 if (invoiceAgencySetting == null) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L488 | via=InsertSelectiveMapper.insertSelective
- #2 | kind=write | sqlOp=DML | table=xhy_invoice_agency_setting | operation=settingMapper.updateByPrimaryKeySelective(agencySetting) | branch=L485 else !(invoiceAgencySetting == null) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L492 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #3 | kind=read | sqlOp=SELECT | table=xhy_invoice_agency_setting | operation=settingMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L477 | via=dao-method-heuristic

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(arr.length < 3,"暂不支持该区域！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L483

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_invoice_agency_setting ← operation=settingMapper.insertSelective(agencySetting) callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L488；branch=L485 if (invoiceAgencySetting == null)
- 表 xhy_invoice_agency_setting ← operation=settingMapper.updateByPrimaryKeySelective(agencySetting) callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L492；branch=L485 else !(invoiceAgencySetting == null)

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 2 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminInvoiceAgencyController sig=saveSetting(com.shy.db.entity.XhyInvoiceAgencySetting) file=xhy-api/src/main/java/com/shy/admin/controller/AdminInvoiceAgencyController.java#L155-L160 incomingBranch=None
```java
 155:     @PostMapping("saveSetting")
 156:     @Operation(summary = "保存开票设置")
 157:     public Object saveSetting(@RequestBody XhyInvoiceAgencySetting agencySetting) {
 158:         invoiceAgencyService.saveSetting(agencySetting);
 159:         return ResponseUtil.ok();
 160:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.InvoiceAgencyServiceImpl sig=saveSetting(com.shy.db.entity.XhyInvoiceAgencySetting) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L480-L494 incomingBranch=None
```java
 480:     @Override
 481:     public void saveSetting(XhyInvoiceAgencySetting agencySetting) {
 482:         String[] arr = agencySetting.getTaxRegion().split(",");
 483:         AssertUtils.error(arr.length < 3, "暂不支持该区域！");
 484:         XhyInvoiceAgencySetting invoiceAgencySetting = getSettingByShId(agencySetting.getShId());
 485:         if (invoiceAgencySetting == null) {
 486:             agencySetting.setCreateTime(new Date());
 487:             agencySetting.setUpdateTime(new Date());
 488:             settingMapper.insertSelective(agencySetting);
 489:         } else {
 490:             agencySetting.setId(invoiceAgencySetting.getId());
 491:             agencySetting.setUpdateTime(new Date());
 492:             settingMapper.updateByPrimaryKeySelective(agencySetting);
 493:         }
 494:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.InvoiceAgencyServiceImpl sig=getSettingByShId(java.lang.Integer) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L473-L478 incomingBranch=None
```java
 473:     @Override
 474:     public XhyInvoiceAgencySetting getSettingByShId(Integer shId) {
 475:         ZPExample example = new ZPExample(XhyInvoiceAgencySetting.class);
 476:         example.and().andEqualTo("shId", shId).andEqualTo("deleted", false);
 477:         return settingMapper.selectByExampleLimitOne(example);
 478:     }
```
