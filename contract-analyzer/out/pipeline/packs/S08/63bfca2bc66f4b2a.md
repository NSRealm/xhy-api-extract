# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::63bfca2bc66f4b2a`
- routeId: `63bfca2bc66f4b2a`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/expert/batchDelete`
- resolvedPath: `/admin/expert/batchDelete`
- controller: `AdminExpertController`
- handlerSignature: `com.shy.admin.controller.AdminExpertController#batchDelete(java.util.List,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminExpertController.java`
- handlerSummary: 批量删除专家库
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| ids | queryOrForm | java.util.List<java.lang.Long> | True |  |  |
| shId | context | java.lang.Integer | False |  | tenant.shId |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 456 | json | application/json |  |
| 2 | return | 200 | 0 | json | application/json |  |
| 3 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 4 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
证据：
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: zp_expert_guide, zp_expert_info
- tablesWritten: zp_expert_guide, zp_expert_info, zp_expert_tag

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=DML | table=zp_expert_tag | operation=expertTagMapper.updateByExampleSelective(expertTag,example) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertTagServiceImpl.java#L101 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #2 | kind=read | sqlOp=SELECT | table=zp_expert_info | operation=expertInfoMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L263 | via=SelectByExampleMapper.selectByExample
- #3 | kind=write | sqlOp=DML | table=zp_expert_info | operation=expertInfoMapper.batchUpdateSelective(expertInfos) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L269 | via=dao-method-heuristic
- #4 | kind=write | sqlOp=DML | table=zp_expert_guide | operation=expertGuideMapper.updateByExampleSelective(guide,example) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertGuideServiceImpl.java#L361 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #5 | kind=read | sqlOp=SELECT | table=zp_expert_guide | operation=expertGuideMapper.selectByExample(example) | branch=L66 if (update > 0) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertGuideServiceImpl.java#L380 | via=SelectByExampleMapper.selectByExample
- #6 | kind=write | sqlOp=DML | table=zp_expert_guide | operation=expertGuideMapper.batchUpdateSelective(expertGuides) | branch=L66 if (update > 0) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertGuideServiceImpl.java#L386 | via=dao-method-heuristic
- #7 | kind=write | sqlOp=DML | table=zp_expert_info | operation=expertInfoMapper.updateByExampleSelective(expertInfo,example) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L315 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
（无业务异常）

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.ExpertCoreServiceImpl | method=batchDelete(java.lang.Integer,java.util.List) | evidence=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L60

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 zp_expert_tag ← operation=expertTagMapper.updateByExampleSelective(expertTag,example) callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertTagServiceImpl.java#L101
- 表 zp_expert_info ← operation=expertInfoMapper.batchUpdateSelective(expertInfos) callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L269
- 表 zp_expert_guide ← operation=expertGuideMapper.updateByExampleSelective(guide,example) callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertGuideServiceImpl.java#L361
- 表 zp_expert_guide ← operation=expertGuideMapper.batchUpdateSelective(expertGuides) callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertGuideServiceImpl.java#L386；branch=L66 if (update > 0)
- 表 zp_expert_info ← operation=expertInfoMapper.updateByExampleSelective(expertInfo,example) callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L315

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 2 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 456

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminExpertController sig=batchDelete(java.util.List,java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminExpertController.java#L104-L112 incomingBranch=None
```java
 104:     @PostMapping("batchDelete")
 105:     @Operation(summary = "批量删除专家库")
 106:     public Object batchDelete(@RequestParam List<Long> ids, @RequestShId Integer shId) {
 107:         if (ids.isEmpty()) {
 108:             return ResponseUtil.fail(456, "请选择需要删除的数据！");
 109:         }
 110:         expertService.batchDelete(shId, ids);
 111:         return ResponseUtil.ok();
 112:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ExpertServiceImpl sig=batchDelete(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertServiceImpl.java#L196-L199 incomingBranch=None
```java
 196:     @Override
 197:     public void batchDelete(Integer shId, List<Long> ids) {
 198:         expertCoreService.batchDelete(shId, ids);
 199:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ExpertCoreServiceImpl sig=batchDelete(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L59-L70 incomingBranch=None
```java
  59:     @Override
  60:     @Transactional(rollbackFor = Exception.class)
  61:     public void batchDelete(Integer shId, List<Long> ids) {
  62:         expertTagService.deleteExpertTags(ids);
  63:         reSortExpert(shId);
  64: 
  65:         int update = expertGuideService.deleteExpertGuideByExpertIds(shId, ids);
  66:         if (update > 0) {
  67:             expertGuideService.reSortGuide(shId);
  68:         }
  69:         deleteExpertByIds(ids);
  70:     }
```

### [4] role=service depth=3 class=com.shy.db.service.impl.ExpertTagServiceImpl sig=deleteExpertTags(java.util.List) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertTagServiceImpl.java#L95-L102 incomingBranch=None
```java
  95:     @Override
  96:     public void deleteExpertTags(List<Long> ids) {
  97:         ZPExample example = new ZPExample(ZpExpertTag.class);
  98:         example.or().andIn("expertId", ids);
  99:         ZpExpertTag expertTag = new ZpExpertTag();
 100:         expertTag.setDeleted(1);
 101:         expertTagMapper.updateByExampleSelective(expertTag, example);
 102:     }
```

### [5] role=service depth=3 class=com.shy.db.service.impl.ExpertCoreServiceImpl sig=reSortExpert(java.lang.Integer) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L257-L270 incomingBranch=None
```java
 257:     @Override
 258:     public void reSortExpert(Integer shId) {
 259:         ZPExample example = new ZPExample(ZpExpertInfo.class);
 260:         example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("status", ExpertStatusEnum.NORMAL.getKey());
 261:         example.setOrderByClause("sort_order");
 262:         example.selectProperties("id");
 263:         List<ZpExpertInfo> expertInfos = expertInfoMapper.selectByExample(example);
 264:         if (expertInfos.isEmpty()) {
 265:             return;
 266:         }
 267:         AtomicInteger sort = new AtomicInteger(1);
 268:         expertInfos.forEach(e -> e.setSortOrder(sort.getAndIncrement()));
 269:         expertInfoMapper.batchUpdateSelective(expertInfos);
 270:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.ExpertGuideServiceImpl sig=deleteExpertGuideByExpertIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertGuideServiceImpl.java#L353-L362 incomingBranch=None
```java
 353:     @Override
 354:     public int deleteExpertGuideByExpertIds(Integer shId, List<Long> ids) {
 355:         ZPExample example = new ZPExample(ZpExpertGuide.class);
 356:         example.or().andIn("expertId", ids).andEqualTo("deleted", 0)
 357:                 .andEqualTo("shId", shId);
 358:         ZpExpertGuide guide = new ZpExpertGuide();
 359:         guide.setUpdateTime(new Date());
 360:         guide.setDeleted(true);
 361:         return expertGuideMapper.updateByExampleSelective(guide, example);
 362:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.ExpertGuideServiceImpl sig=reSortGuide(java.lang.Integer) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertGuideServiceImpl.java#L374-L387 incomingBranch=L66 if (update > 0)
```java
 374:     @Override
 375:     public void reSortGuide(Integer shId) {
 376:         ZPExample example = new ZPExample(ZpExpertGuide.class);
 377:         example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
 378:         example.setOrderByClause("sort_order");
 379:         example.selectProperties("id");
 380:         List<ZpExpertGuide> expertGuides = expertGuideMapper.selectByExample(example);
 381:         if (expertGuides.isEmpty()) {
 382:             return;
 383:         }
 384:         AtomicInteger sort = new AtomicInteger(1);
 385:         expertGuides.forEach(e -> e.setSortOrder(sort.getAndIncrement()));
 386:         expertGuideMapper.batchUpdateSelective(expertGuides);
 387:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.ExpertCoreServiceImpl sig=deleteExpertByIds(java.util.List) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L309-L316 incomingBranch=None
```java
 309:     private void deleteExpertByIds(List<Long> ids) {
 310:         ZPExample example = new ZPExample(ZpExpertInfo.class);
 311:         example.or().andIn("id", ids);
 312:         ZpExpertInfo expertInfo = new ZpExpertInfo();
 313:         expertInfo.setDeleted(true);
 314:         expertInfo.setUpdateTime(new Date());
 315:         expertInfoMapper.updateByExampleSelective(expertInfo, example);
 316:     }
```
