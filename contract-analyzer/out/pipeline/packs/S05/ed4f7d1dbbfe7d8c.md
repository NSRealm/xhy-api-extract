# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::ed4f7d1dbbfe7d8c`
- routeId: `ed4f7d1dbbfe7d8c`
- service: `xhy-api`
- complexity: `SIMPLE_CRUD`
- methods: GET
- declaredPath: `/${minaCp.name}/wx/album/getAlbumTypeList`
- resolvedPath: `/mina/wx/album/getAlbumTypeList`
- controller: `WxAlbumController`
- handlerSignature: `com.shy.wx.controller.WxAlbumController#getAlbumTypeList(java.lang.Integer,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxAlbumController.java`
- handlerSummary: 
- authLevel: `mina_bearer_or_legacy`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.mina-anonymous] 会员端 /mina/** 匿名准入；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | query | java.lang.Integer | True |  |  |
| type | query | java.lang.Integer | False |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_classification, zp_album
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_album | operation=albumMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumServiceImpl.java#L101 | via=SelectByExampleMapper.selectByExample
- #2 | kind=read | sqlOp=SELECT | table=xhy_classification | operation=classificationMapper.selectByExample(example) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L59 | via=SelectByExampleMapper.selectByExample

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
- 0, 443, 445

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxAlbumController sig=getAlbumTypeList(java.lang.Integer,java.lang.Integer) file=xhy-api/src/main/java/com/shy/wx/controller/WxAlbumController.java#L78-L85 incomingBranch=None
```java
  78:     @GetMapping("getAlbumTypeList")
  79:     public Object getAlbumTypeList(@RequestParam Integer shId, Integer type) {
  80:         List<XhyClassification> tagList = albumService.getAlbumTagList(shId, type);
  81:         Map<String, Object> map = new HashMap<>(2);
  82:         map.put("list", tagList);
  83:         map.put("total", tagList.size());
  84:         return ResponseUtil.ok(map);
  85:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.AlbumServiceImpl sig=getAlbumTagList(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumServiceImpl.java#L477-L489 incomingBranch=None
```java
 477:     @Override
 478:     public List<XhyClassification> getAlbumTagList(Integer shId, Integer type) {
 479:         List<XhyClassification> tagList = classificationService.getListByType(shId, ClassificationTypeEnum.ALBUM.getType(), null);
 480:         List<TkAlbum> list = selectList(shId, null, type, null, null, null);
 481:         Stream<TkAlbum> albumStream = list.stream().filter(e -> e.getTagId() != null);
 482:         if (type != null) {
 483:             albumStream = albumStream.filter(e -> Objects.equals(e.getType(), type));
 484:         }
 485:         Map<Integer, List<TkAlbum>> tagAlbumMap = albumStream.collect(Collectors.groupingBy(TkAlbum::getTagId));
 486:         Set<Integer> tagIds = tagAlbumMap.keySet();
 487:         tagList = tagList.stream().filter(e -> tagIds.contains(e.getId())).collect(Collectors.toList());
 488:         return tagList;
 489:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ClassificationServiceImpl sig=getListByType(java.lang.Integer,java.lang.Integer,java.lang.Boolean) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L38-L41 incomingBranch=None
```java
  38:     @Override
  39:     public List<XhyClassification> getListByType(Integer shId, Integer type, Boolean isShow) {
  40:         return getListByType(shId, type, null, isShow, null, null);
  41:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.AlbumServiceImpl sig=selectList(int,java.lang.Integer,java.lang.Integer,java.lang.Boolean,java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumServiceImpl.java#L82-L102 incomingBranch=None
```java
  82:     private List<TkAlbum> selectList(int shId, Integer branchId, Integer type, Boolean online, Integer tagId, String keyword) {
  83:         ZPExample example = new ZPExample(TkAlbum.class);
  84:         Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
  85:         if (branchId != null) {
  86:             criteria.andEqualTo("branchId", branchId);
  87:         }
  88:         if (type != null) {
  89:             criteria.andEqualTo("type", type);
  90:         }
  91:         if (online != null) {
  92:             criteria.andEqualTo("publishStatus", online);
  93:         }
  94:         if (tagId != null) {
  95:             criteria.andEqualTo("tagId", tagId);
  96:         }
  97:         if (StringUtils.isNotBlank(keyword)) {
  98:             criteria.andLike("title", "%" + keyword + "%");
  99:         }
 100:         example.setOrderByClause("shooting_time desc");
 101:         return albumMapper.selectByExample(example);
 102:     }
```

### [5] role=service depth=3 class=com.shy.db.service.impl.ClassificationServiceImpl sig=getListByType(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Boolean,java.lang.String,java.lang.String) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L43-L60 incomingBranch=None
```java
  43:     @Override
  44:     public List<XhyClassification> getListByType(Integer shId, Integer type, Integer parentId, Boolean isShow, String sortField, String sortType) {
  45:         ZPExample example = new ZPExample(XhyClassification.class);
  46:         Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("type", type)
  47:                 .andEqualTo("deleted", 0);
  48:         if (isShow != null && isShow) {
  49:             criteria.andEqualTo("isShow", 1);
  50:         }
  51:         if (parentId != null) {
  52:             criteria.andEqualTo("parentId", parentId);
  53:         }
  54:         if(CommonUtil.isBlank(sortField) || CommonUtil.isBlank(sortType)){
  55:             example.setOrderByClause("sort_order asc, id ");
  56:         }else{
  57:             example.setOrderByClause(sortField + " " + sortType);
  58:         }
  59:         return classificationMapper.selectByExample(example);
  60:     }
```
