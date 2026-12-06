# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::9ced305ce8ed6afd`
- routeId: `9ced305ce8ed6afd`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/admin/expertExtract/resultList`
- resolvedPath: `/admin/expertExtract/resultList`
- controller: `AdminExpertExtractController`
- handlerSignature: `com.shy.admin.controller.AdminExpertExtractController#resultList(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminExpertExtractController.java`
- handlerSummary: 抽签详情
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
| shId | context | java.lang.Integer | False |  | tenant.shId |
| status | query | java.lang.Integer | False |  |  |
| extractId | query | java.lang.Integer | True |  |  |
| page | query | java.lang.Integer | False | 1 |  |
| size | query | java.lang.Integer | False | 10 |  |
| keyword | query | java.lang.String | False |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（1 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertExtractServiceImpl.java#L220`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertExtractServiceImpl.java#L220`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_classification, xhy_expert_extract, xhy_expert_extract_result, xhy_global_config, xhy_user, zp_expert_info, zp_expert_tag
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_expert_tag | operation=expertExtractResultMapper.resultList(shId,status,extractId,keyword) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertExtractServiceImpl.java#L333 | xmlEvidence=xhy-biz/xhy-biz-expert/src/main/resources/com/shy/db/dao/XhyExpertExtractResultMapper.xml#L29-70 | dynamicTags=if
- #2 | kind=read | sqlOp=SELECT | table=xhy_classification | operation=expertExtractResultMapper.resultList(shId,status,extractId,keyword) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertExtractServiceImpl.java#L333 | xmlEvidence=xhy-biz/xhy-biz-expert/src/main/resources/com/shy/db/dao/XhyExpertExtractResultMapper.xml#L29-70 | dynamicTags=if
- #3 | kind=read | sqlOp=SELECT | table=xhy_expert_extract_result | operation=expertExtractResultMapper.resultList(shId,status,extractId,keyword) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertExtractServiceImpl.java#L333 | xmlEvidence=xhy-biz/xhy-biz-expert/src/main/resources/com/shy/db/dao/XhyExpertExtractResultMapper.xml#L29-70 | dynamicTags=if
- #4 | kind=read | sqlOp=SELECT | table=zp_expert_info | operation=expertExtractResultMapper.resultList(shId,status,extractId,keyword) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertExtractServiceImpl.java#L333 | xmlEvidence=xhy-biz/xhy-biz-expert/src/main/resources/com/shy/db/dao/XhyExpertExtractResultMapper.xml#L29-70 | dynamicTags=if
- #5 | kind=read | sqlOp=SELECT | table=xhy_user | operation=expertExtractResultMapper.resultList(shId,status,extractId,keyword) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertExtractServiceImpl.java#L333 | xmlEvidence=xhy-biz/xhy-biz-expert/src/main/resources/com/shy/db/dao/XhyExpertExtractResultMapper.xml#L29-70 | dynamicTags=if
- #6 | kind=read | sqlOp=SELECT | table=xhy_expert_extract_result | operation=expertExtractResultMapper.selectCountByExample(example) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertExtractServiceImpl.java#L383 | via=SelectCountByExampleMapper.selectCountByExample
- #7 | kind=read | sqlOp=SELECT | table=xhy_expert_extract | operation=expertExtractMapper.selectByPrimaryKeyWithTenant(extractId,shId) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertExtractServiceImpl.java#L219 | via=dao-method-heuristic
- #8 | kind=read | sqlOp=SELECT | table=xhy_global_config | operation=globalConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L58 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(extract == null || Boolean.TRUE.equals(extract.getDeleted()),"抽签事项不存在") | ev=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertExtractServiceImpl.java#L220

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- （tablesWritten 为空，无需 db_write 条目）

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 0 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminExpertExtractController sig=resultList(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String) file=xhy-api/src/main/java/com/shy/admin/controller/AdminExpertExtractController.java#L44-L50 incomingBranch=None
```java
  44:     @Operation(summary = "抽签详情")
  45:     @GetMapping("resultList")
  46:     public Object resultList(@RequestShId Integer shId, Integer status, @RequestParam Integer extractId,
  47:                        @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size,
  48:                        String keyword) {
  49:         return ResponseUtil.ok(expertExtractService.resultList(shId, status, extractId, page, size, keyword));
  50:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ExpertExtractServiceImpl sig=resultList(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertExtractServiceImpl.java#L330-L352 incomingBranch=None
```java
 330:     @Override
 331:     public Map<String, Object> resultList(Integer shId, Integer status, Integer extractId, Integer page, Integer size, String keyword) {
 332:         PageHelper.startPage(page, size);
 333:         List<ExpertExtractResultVo> list = expertExtractResultMapper.resultList(shId, status, extractId, keyword);
 334:         // 校验列表是否添加手机号掩码
 335:         checkListCoverMobile(shId, list);
 336:         int passExpertNum = countByStatus(shId, 1, extractId);
 337:         int todoNum = countByStatus(shId, 0, extractId);
 338:         int rejectNum = countByStatus(shId, -1, extractId);
 339:         int avoidedNum = countByStatus(shId, -2, extractId);
 340:         // 结果列表按登录租户查回事项，避免仅凭 extractId 读出他租户的抽签配置
 341:         XhyExpertExtract expertExtract = requireExtract(extractId, shId);
 342:         Map<String, Object> map = new HashMap<>();
 343:         map.put("total", ((int) PageInfo.of(list).getTotal()));
 344:         map.put("list", list);
 345:         map.put("passExpertNum", passExpertNum);
 346:         map.put("todoNum", todoNum);
 347:         map.put("rejectNum", rejectNum);
 348:         map.put("avoidedNum", avoidedNum);
 349:         map.put("toDraw", expertExtract.getSelectNum() - passExpertNum - todoNum);
 350:         map.put("expertExtract", expertExtract);
 351:         return map;
 352:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ExpertExtractServiceImpl sig=checkListCoverMobile(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertExtractServiceImpl.java#L354-L369 incomingBranch=None
```java
 354:     /**
 355:      * 校验列表是否添加手机号掩码，根据 chamber 的列表手机掩码配置决定
 356:      */
 357:     private void checkListCoverMobile(Integer shId, List<ExpertExtractResultVo> list) {
 358:         if (CollUtil.isEmpty(list)) {
 359:             return;
 360:         }
 361:         if (!chamberConfigService.checkListCoverMobile(shId, true)) {
 362:             return;
 363:         }
 364:         for (ExpertExtractResultVo record : list) {
 365:             if (record != null && record.getMobile() != null) {
 366:                 record.setMobile(MobileCoverUtil.coverMobile(record.getMobile()));
 367:             }
 368:         }
 369:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.ExpertExtractServiceImpl sig=countByStatus(java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertExtractServiceImpl.java#L379-L384 incomingBranch=None
```java
 379:     public int countByStatus(Integer shId, Integer status, Integer extractId){
 380:         ZPExample example = new ZPExample(XhyExpertExtractResult.class);
 381:         example.and().andEqualTo("shId", shId).andEqualTo("status", status)
 382:                 .andEqualTo("extractId", extractId).andEqualTo("deleted", false);
 383:         return expertExtractResultMapper.selectCountByExample(example);
 384:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.ExpertExtractServiceImpl sig=requireExtract(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertExtractServiceImpl.java#L215-L222 incomingBranch=None
```java
 215:     /**
 216:      * 管理端按登录租户取抽签事项，防止仅凭 id 操作他租户数据。
 217:      */
 218:     private XhyExpertExtract requireExtract(Integer extractId, Integer shId) {
 219:         XhyExpertExtract extract = expertExtractMapper.selectByPrimaryKeyWithTenant(extractId, shId);
 220:         AssertUtils.error(extract == null || Boolean.TRUE.equals(extract.getDeleted()), "抽签事项不存在");
 221:         return extract;
 222:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.ChamberConfigServiceImpl sig=checkListCoverMobile(java.lang.Integer,java.lang.Boolean) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L325-L332 incomingBranch=None
```java
 325:     @Override
 326:     public boolean checkListCoverMobile(Integer shId, Boolean needCoverMobile) {
 327:         if (needCoverMobile == null) {
 328:             return true;
 329:         }
 330:         XhyGlobalConfig chamberSetting = getGlobalConfig(shId);
 331:         return needCoverMobile && chamberSetting != null && chamberSetting.getListCoverMobile();
 332:     }
```

### [7] role=other depth=3 class=com.shy.common.util.MobileCoverUtil sig=coverMobile(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/MobileCoverUtil.java#L21-L23 incomingBranch=L365 if (record != null && record.getMobile() != null)
```java
  21:     public static String coverMobile(String mobile) {
  22:         return DesensitizedUtil.mobilePhone(mobile);
  23:     }
```

### [8] role=service depth=4 class=com.shy.db.service.impl.ChamberConfigServiceImpl sig=getGlobalConfig(java.lang.Integer) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L56-L59 incomingBranch=None
```java
  56:     @Override
  57:     public XhyGlobalConfig getGlobalConfig(Integer shId) {
  58:         return globalConfigMapper.selectByPrimaryKey(shId);
  59:     }
```
