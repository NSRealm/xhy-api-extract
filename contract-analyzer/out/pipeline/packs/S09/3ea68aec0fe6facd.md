# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::3ea68aec0fe6facd`
- routeId: `3ea68aec0fe6facd`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/admin/product/list`
- resolvedPath: `/admin/product/list`
- controller: `AdminProductController`
- handlerSignature: `com.shy.admin.controller.AdminProductController#list(java.lang.Integer,java.lang.String,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Boolean,java.lang.Integer,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminProductController.java`
- handlerSummary: 产品列表
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [response.json-view] 响应 DTO 字段按 Jackson @JsonView 视图裁剪；evidence: `xhy-common/src/main/java/com/shy/common/config/LongToJsonConfig.java#L30-L113`、`xhy-common/src/main/java/com/shy/common/itfc/ListView.java#L1-L8`、`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/entity/XhyProduct.java#L18-L140`、`xhy-biz/xhy-biz-exhibition/src/main/java/com/shy/db/entity/ZpExhibition.java#L17-L90`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | context | java.lang.Integer | False |  | tenant.shId |
| companyName | query | java.lang.String | False |  |  |
| productName | query | java.lang.String | False |  |  |
| tagId | query | java.lang.Integer | False |  |  |
| audit | query | java.lang.Integer | False |  |  |
| online | query | java.lang.Boolean | False |  |  |
| page | query | java.lang.Integer | False | 1 |  |
| size | query | java.lang.Integer | False | 10 |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 3 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_company, xhy_product, zp_article_interactive, zp_supply_demand_tag
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_product | operation=productMapper.getList(shId,companyName,productName,productIds,audit,online) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L69 | xmlEvidence=xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyProductMapper.xml#L43-68 | dynamicTags=foreach/if
- #2 | kind=read | sqlOp=SELECT | table=xhy_company | operation=productMapper.getList(shId,companyName,productName,productIds,audit,online) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L69 | xmlEvidence=xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyProductMapper.xml#L43-68 | dynamicTags=foreach/if
- #3 | kind=read | sqlOp=SELECT | table=zp_supply_demand_tag | operation=demandTagMapper.selectByExample(tagExample) | branch=L61 if (tagId != null) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L66 | via=SelectByExampleMapper.selectByExample
- #4 | kind=read | sqlOp=SELECT | table=zp_article_interactive | operation=articleInteractiveMapper.getArticleInteractiveDataByTypeAndIds(shId,ids,type) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L264 | xmlEvidence=xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/ZpArticleInteractiveMapper.xml#L51-69 | dynamicTags=foreach
- #5 | kind=read | sqlOp=SELECT | table=zp_article_interactive | operation=articleInteractiveMapper.getArticleInteractiveDifDataByTypeAndIds(shId,ids,type) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L266 | xmlEvidence=xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/ZpArticleInteractiveMapper.xml#L70-87 | dynamicTags=foreach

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
- （tablesWritten 为空，无需 db_write 条目）

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 1 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 445

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminProductController sig=list(java.lang.Integer,java.lang.String,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Boolean,java.lang.Integer,java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminProductController.java#L29-L36 incomingBranch=None
```java
  29:     @JsonView(XhyProduct.ListView.class)
  30:     @Operation(summary="产品列表")
  31:     @GetMapping("list")
  32:     public Object list(@RequestShId Integer shId, String companyName, String productName, Integer tagId,
  33:                        Integer audit, Boolean online,
  34:                        @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
  35:         return ResponseUtil.ok(productService.getPage(shId, companyName, productName, tagId, audit, online, page, size));
  36:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ProductServiceImpl sig=getPage(java.lang.Integer,java.lang.String,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Boolean,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L57-L78 incomingBranch=None
```java
  57:     @Override
  58:     public Map<String, Object> getPage(Integer shId, String companyName, String productName, Integer tagId, Integer audit, Boolean online, Integer page, Integer size) {
  59: 
  60:         List<Long> productIds = new ArrayList<>();
  61:         if (tagId != null) {
  62:             List<ZpSupplyDemandTag> supplyDemandTagList = sdTagService.getSdTagsByTagId(shId, tagId);
  63:             productIds = supplyDemandTagList.stream().map(ZpSupplyDemandTag::getSupplyDemandId).collect(Collectors.toList());
  64:             if (productIds.isEmpty()) {
  65:                 return new HashMap<>(0);
  66:             }
  67:         }
  68:         PageHelper.startPage(page, size);
  69:         List<XhyProduct> list = productMapper.getList(shId, companyName, productName, productIds, audit, online);
  70: 
  71:         //获取浏览量数据
  72:         setViewDisplay(shId, list);
  73: 
  74:         Map<String, Object> map = new HashMap<>();
  75:         map.put("count", ((int) PageInfo.of(list).getTotal()));
  76:         map.put("list", list);
  77:         return map;
  78:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.SupplyDemandTagServiceImpl sig=getSdTagsByTagId(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L61-L67 incomingBranch=L61 if (tagId != null)
```java
  61:     @Override
  62:     public List<ZpSupplyDemandTag> getSdTagsByTagId(Integer shId, Integer tagId) {
  63:         ZPExample tagExample = new ZPExample(ZpSupplyDemandTag.class);
  64:         tagExample.or().andEqualTo("shId", shId).andEqualTo("supplyTagId", tagId).andEqualTo("deleted", 0);
  65:         tagExample.selectProperties("supplyDemandId");
  66:         return demandTagMapper.selectByExample(tagExample);
  67:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.ProductServiceImpl sig=setViewDisplay(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L80-L96 incomingBranch=None
```java
  80:     /**
  81:      * 获取浏览量数据
  82:      */
  83:     private void setViewDisplay(Integer shId, List<XhyProduct> list) {
  84:         if (shId == null || list == null || list.isEmpty()) {
  85:             return;
  86:         }
  87:         List<Long> ids = list.stream().map(XhyProduct::getId).collect(Collectors.toList());
  88:         Map<Long, ArticleInteractiveData> dataMap = articleInteractiveService.getDataByTypeAndArticleIds(shId, 10, ids);
  89:         list.forEach(e -> {
  90:             ArticleInteractiveData data = dataMap.get(e.getId());
  91:             if (data != null) {
  92:                 e.setViewCount(data.getViews());
  93:                 e.setViewDisplay(data.getViewsDisplay());
  94:             }
  95:         });
  96:     }
```

### [5] role=service depth=3 class=com.shy.db.service.impl.ArticleInteractiveServiceImpl sig=getDataByTypeAndArticleIds(java.lang.Integer,int,java.util.List) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L261-L280 incomingBranch=None
```java
 261:     @Override
 262:     public Map<Long, ArticleInteractiveData> getDataByTypeAndArticleIds(Integer shId, int type, List<Long> ids) {
 263:         //所有浏览和点赞数据
 264:         List<ArticleInteractiveData> dataList = articleInteractiveMapper.getArticleInteractiveDataByTypeAndIds(shId, ids, type);
 265:         //虚构的浏览和点赞数据，console手动调整数据时会生成
 266:         List<ArticleInteractiveData> difData = articleInteractiveMapper.getArticleInteractiveDifDataByTypeAndIds(shId, ids, type);
 267:         Map<Long, ArticleInteractiveData> difMap = difData.stream().collect(Collectors.toMap(ArticleInteractiveData::getArticleId, e -> e));
 268:         dataList.forEach(e -> {
 269:             ArticleInteractiveData dif = difMap.get(e.getArticleId());
 270:             //设置实际数据
 271:             //浏览和点赞数据减去虚构数据 = 实际数据
 272:             e.setViews(e.getViewsDisplay());
 273:             e.setLikes(e.getLikesDisplay());
 274:             if (dif != null) {
 275:                 e.setViews(e.getViews() - dif.getViewDif());
 276:                 e.setLikes(e.getLikes() - dif.getLikesDif());
 277:             }
 278:         });
 279:         return dataList.stream().collect(Collectors.toMap(ArticleInteractiveData::getArticleId, e -> e));
 280:     }
```
