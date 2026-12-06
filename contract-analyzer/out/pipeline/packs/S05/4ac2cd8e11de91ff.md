# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::4ac2cd8e11de91ff`
- routeId: `4ac2cd8e11de91ff`
- service: `xhy-api`
- complexity: `BRANCHED`
- methods: POST
- declaredPath: `/${minaCp.name}/exhibition/addProducts`
- resolvedPath: `/mina/exhibition/addProducts`
- controller: `WxExhibitionController`
- handlerSignature: `com.shy.wx.controller.WxExhibitionController#addProducts(java.lang.Integer,java.lang.Long,java.util.List,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxExhibitionController.java`
- handlerSummary: 将商品加入展会
- authLevel: `mina_bearer_or_legacy`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
- keyCrosscutting:
  - [ratelimit.global-ip-uri] 全局 IP+URI 频控与官网关闭开关过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L45-L48`、`xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L33-L179`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L66`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L181`
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.mina-anonymous] 会员端 /mina/** 匿名准入；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [aop.idempotent] 并发防重幂等锁（@Idempotent）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L64`、`xhy-common/src/main/java/com/shy/common/annotation/Idempotent.java#L28-L48`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L137`、`xhy-common/src/main/java/com/shy/common/util/IdempotentKeyUtil.java#L35-L246`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | queryOrForm | java.lang.Integer | True |  |  |
| exhibitionId | queryOrForm | java.lang.Long | True |  |  |
| productIds | queryOrForm | java.util.List<java.lang.Long> | True |  |  |
| companyId | queryOrForm | java.lang.Long | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（2 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-exhibition/src/main/java/com/shy/db/service/impl/ExhibitionServiceImpl.java#L510`、`xhy-biz/xhy-biz-exhibition/src/main/java/com/shy/db/service/impl/ExhibitionServiceImpl.java#L516`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_product, zp_exhibition_product
- tablesWritten: zp_exhibition_product

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_exhibition_product | operation=exhibitionProductMapper.getSelectedProductIds(shId,companyId,exhibitionId) | callSite=xhy-biz/xhy-biz-exhibition/src/main/java/com/shy/db/service/impl/ExhibitionServiceImpl.java#L522 | xmlEvidence=xhy-biz/xhy-biz-exhibition/src/main/resources/com/shy/db/dao/ZpExhibitionProductMapper.xml#L16-24
- #2 | kind=read | sqlOp=SELECT | table=xhy_product | operation=exhibitionProductMapper.getSelectedProductIds(shId,companyId,exhibitionId) | callSite=xhy-biz/xhy-biz-exhibition/src/main/java/com/shy/db/service/impl/ExhibitionServiceImpl.java#L522 | xmlEvidence=xhy-biz/xhy-biz-exhibition/src/main/resources/com/shy/db/dao/ZpExhibitionProductMapper.xml#L16-24
- #3 | kind=write | sqlOp=DML | table=zp_exhibition_product | operation=exhibitionProductMapper.batchInsertSelective(exhibitionProducts) | branch=L543 if (!exhibitionProducts.isEmpty()) | callSite=xhy-biz/xhy-biz-exhibition/src/main/java/com/shy/db/service/impl/ExhibitionServiceImpl.java#L544 | via=dao-method-heuristic
- #4 | kind=read | sqlOp=SELECT | table=xhy_product | operation=productMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L277 | via=SelectByExampleMapper.selectByExample
- #5 | kind=write | sqlOp=DML | table=zp_exhibition_product | operation=exhibitionProductMapper.deleteByExample(example) | branch=L548 if (!dbExhibitionProductIds.isEmpty()) | callSite=xhy-biz/xhy-biz-exhibition/src/main/java/com/shy/db/service/impl/ExhibitionServiceImpl.java#L556 | via=DeleteByExampleMapper.deleteByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L509 if (productIds == null || productIds.isEmpty()) | snippet=new ValidateException("请选择需要发布的产品") | ev=xhy-biz/xhy-biz-exhibition/src/main/java/com/shy/db/service/impl/ExhibitionServiceImpl.java#L510
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L515 if (products == null || products.isEmpty()) | snippet=new ValidateException("当前选中产品都不能发布，请检查审核状态和上线状态") | ev=xhy-biz/xhy-biz-exhibition/src/main/java/com/shy/db/service/impl/ExhibitionServiceImpl.java#L516

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 zp_exhibition_product ← operation=exhibitionProductMapper.batchInsertSelective(exhibitionProducts) callSite=xhy-biz/xhy-biz-exhibition/src/main/java/com/shy/db/service/impl/ExhibitionServiceImpl.java#L544；branch=L543 if (!exhibitionProducts.isEmpty())
- 表 zp_exhibition_product ← operation=exhibitionProductMapper.deleteByExample(example) callSite=xhy-biz/xhy-biz-exhibition/src/main/java/com/shy/db/service/impl/ExhibitionServiceImpl.java#L556；branch=L548 if (!dbExhibitionProductIds.isEmpty())

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 2 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxExhibitionController sig=addProducts(java.lang.Integer,java.lang.Long,java.util.List,java.lang.Long) file=xhy-api/src/main/java/com/shy/wx/controller/WxExhibitionController.java#L81-L87 incomingBranch=None
```java
  81:     @Operation(summary="将商品加入展会")
  82:     @PostMapping("addProducts")
  83:     @Idempotent
  84:     public Object addProducts(@RequestParam Integer shId, @RequestParam Long exhibitionId, @RequestParam(name = "productIds") List<Long> productIds, @RequestParam Long companyId) {
  85:         exhibitionService.addProducts(shId, exhibitionId, companyId, productIds);
  86:         return ResponseUtil.ok();
  87:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ExhibitionServiceImpl sig=addProducts(java.lang.Integer,java.lang.Long,java.lang.Long,java.util.List) file=xhy-biz/xhy-biz-exhibition/src/main/java/com/shy/db/service/impl/ExhibitionServiceImpl.java#L507-L551 incomingBranch=None
```java
 507:     @Override
 508:     public void addProducts(Integer shId, Long exhibitionId, Long companyId, List<Long> productIds) {
 509:         if (productIds == null || productIds.isEmpty()) {
 510:             throw new ValidateException("请选择需要发布的产品");
 511:         }
 512:         //1，只能上线已审核通过并且已上线的产品
 513:         List<XhyProduct> products = productService.findByProductIds(shId, productIds);
 514: 
 515:         if (products == null || products.isEmpty()) {
 516:             throw new ValidateException("当前选中产品都不能发布，请检查审核状态和上线状态");
 517:         }
 518: 
 519:         productIds = products.stream().map(XhyProduct::getId).collect(Collectors.toList());
 520: 
 521:         //2, 获取数据库中当前展会当前公司下的所有已选择的产品
 522:         List<Long> dbExhibitionProductIds = exhibitionProductMapper.getSelectedProductIds(shId, companyId, exhibitionId);
 523: 
 524:         //取交集
 525:         List<Long> retainList = new ArrayList<>(productIds);
 526:         retainList.retainAll(dbExhibitionProductIds);
 527:         //新增的集合
 528:         productIds.removeAll(retainList);
 529:         //删除的集合
 530:         dbExhibitionProductIds.removeAll(retainList);
 531: 
 532:         //3，新增新的关联关系
 533:         List<ZpExhibitionProduct> exhibitionProducts = new ArrayList<>();
 534:         for (Long productId : productIds) {
 535:             ZpExhibitionProduct exhibitionProduct = new ZpExhibitionProduct();
 536:             exhibitionProduct.setExhibitionId(exhibitionId);
 537:             exhibitionProduct.setProductId(productId);
 538:             exhibitionProduct.setShId(shId);
 539:             exhibitionProduct.setCreateTime(new Date());
 540:             exhibitionProduct.setUpdateTime(new Date());
 541:             exhibitionProducts.add(exhibitionProduct);
 542:         }
 543:         if (!exhibitionProducts.isEmpty()) {
 544:             exhibitionProductMapper.batchInsertSelective(exhibitionProducts);
 545:         }
 546: 
 547:         //4，删除关联关系
 548:         if (!dbExhibitionProductIds.isEmpty()) {
 549:             deleteExhibitionProducts(shId, exhibitionId, dbExhibitionProductIds);
 550:         }
 551:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ProductServiceImpl sig=findByProductIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L272-L278 incomingBranch=None
```java
 272:     @Override
 273:     public List<XhyProduct> findByProductIds(Integer shId, List<Long> productIds) {
 274:         ZPExample example = new ZPExample(XhyProduct.class);
 275:         example.and().andEqualTo("shId", shId).andIn("id", productIds).andEqualTo("online", true)
 276:                 .andEqualTo("deleted", 0).andEqualTo("audit", 1);
 277:         return productMapper.selectByExample(example);
 278:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.ExhibitionServiceImpl sig=deleteExhibitionProducts(java.lang.Integer,java.lang.Long,java.util.List) file=xhy-biz/xhy-biz-exhibition/src/main/java/com/shy/db/service/impl/ExhibitionServiceImpl.java#L553-L557 incomingBranch=L548 if (!dbExhibitionProductIds.isEmpty())
```java
 553:     public void deleteExhibitionProducts(Integer shId, Long exhibitionId, List<Long> productIds) {
 554:         ZPExample example = new ZPExample(ZpExhibitionProduct.class);
 555:         example.and().andEqualTo("shId", shId).andEqualTo("exhibitionId", exhibitionId).andIn("productId", productIds);
 556:         exhibitionProductMapper.deleteByExample(example);
 557:     }
```
