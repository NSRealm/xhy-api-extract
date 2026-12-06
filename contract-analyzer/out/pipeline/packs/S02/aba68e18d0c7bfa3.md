# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::aba68e18d0c7bfa3`
- routeId: `aba68e18d0c7bfa3`
- service: `xhy-api`
- complexity: `SIMPLE_CRUD`
- methods: GET
- declaredPath: `/pcWeb/album/photos`
- resolvedPath: `/pcWeb/album/photos`
- controller: `PcAlbumController`
- handlerSignature: `com.shy.pcWeb.controller.PcAlbumController#photos(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/pcWeb/controller/PcAlbumController.java`
- handlerSummary: 
- authLevel: `public_ignore_path`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
- keyCrosscutting:
  - [auth.ignore-path] 安全链白名单（完全跳过认证与主体校验）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
  - [ratelimit.global-ip-uri] 全局 IP+URI 频控与官网关闭开关过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L45-L48`、`xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L33-L179`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L66`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L181`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.domain-mapping-api] 官网域名映射租户/站点注入（xhy-api @DomainMapping）；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/DomainMappingResolverRegistrar.java#L65-L67`、`xhy-api/src/main/java/com/shy/pcWeb/config/DomainMappingResolverRegistrar.java#L34-L70`、`xhy-api/src/main/java/com/shy/pcWeb/config/ShIdDomainMappingResolver.java#L29-L145`、`xhy-api/src/main/java/com/shy/pcWeb/config/anno/DomainMapping.java#L14-L17`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| mappingShId | context | java.lang.Integer | False |  | pcWeb.domainShId |
| albumId | query | java.lang.Integer | True |  |  |
| page | query | java.lang.Integer | False | 1 |  |
| size | query | java.lang.Integer | False | 10 |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: zp_album, zp_album_photo
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_album | operation=albumMapper.selectByPrimaryKey(albumId) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumServiceImpl.java#L377 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=zp_album | operation=albumMapper.selectPublishTime(shId) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumServiceImpl.java#L385 | xmlEvidence=xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/TkAlbumMapper.xml#L34-41
- #3 | kind=read | sqlOp=SELECT | table=zp_album_photo | operation=photoMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumPhotoServiceImpl.java#L46 | via=SelectByExampleMapper.selectByExample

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
- 本接口共 0 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.pcWeb.controller.PcAlbumController sig=photos(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-api/src/main/java/com/shy/pcWeb/controller/PcAlbumController.java#L45-L50 incomingBranch=None
```java
  45:     @GetMapping("photos")
  46:     public Object photos(@DomainMapping Integer mappingShId,@RequestParam Integer albumId,
  47:                          @RequestParam(defaultValue = "1")Integer page,@RequestParam(defaultValue = "10")Integer size){
  48:         Map<String, Object> map = albumService.getPcAlbumPhotoList(mappingShId, albumId, page, size);
  49:         return ResponseUtil.ok(map);
  50:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.AlbumServiceImpl sig=getPcAlbumPhotoList(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumServiceImpl.java#L375-L395 incomingBranch=None
```java
 375:     @Override
 376:     public Map<String, Object> getPcAlbumPhotoList(Integer shId, Integer albumId, Integer page, Integer limit) {
 377:         TkAlbum album = albumMapper.selectByPrimaryKey(albumId);
 378:         PageHelper.startPage(page, limit);
 379:         List<TkAlbumPhoto> list = albumPhotoService.selectListByAlbum(albumId, shId, true);
 380: 
 381:         if (null == list) {
 382:             return null;
 383:         }
 384: 
 385:         ZpAlbumPublishTime publishTime = albumMapper.selectPublishTime(shId);
 386: 
 387:         Map<String, Object> map = new HashMap<>();
 388:         map.put("count", ((int) PageInfo.of(list).getTotal()));
 389:         map.put("total", ((int) PageInfo.of(list).getTotal()));
 390:         map.put("list", list);
 391:         map.put("album", album);
 392:         map.put("publishTime", publishTime);
 393: 
 394:         return map;
 395:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.AlbumPhotoServiceImpl sig=selectListByAlbum(java.lang.Integer,java.lang.Integer,java.lang.Boolean) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumPhotoServiceImpl.java#L38-L47 incomingBranch=None
```java
  38:     @Override
  39:     public List<TkAlbumPhoto> selectListByAlbum(Integer id, Integer shId, Boolean online) {
  40:         ZPExample example = new ZPExample(TkAlbumPhoto.class);
  41:         Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("albumId", id).andEqualTo("deleted", 0);
  42:         if (online != null && online) {
  43:             criteria.andEqualTo("online", true);
  44:         }
  45:         example.setOrderByClause("sort_order");
  46:         return photoMapper.selectByExample(example);
  47:     }
```
