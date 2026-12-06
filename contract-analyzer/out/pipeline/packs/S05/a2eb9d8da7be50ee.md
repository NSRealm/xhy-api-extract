# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::a2eb9d8da7be50ee`
- routeId: `a2eb9d8da7be50ee`
- service: `xhy-api`
- complexity: `BRANCHED`
- methods: POST
- declaredPath: `/${minaCp.name}/wx/CosInfo/insertCosInfo`
- resolvedPath: `/mina/wx/CosInfo/insertCosInfo`
- controller: `WxCosInfoController`
- handlerSignature: `com.shy.wx.controller.WxCosInfoController#insertCosInfo(com.shy.db.dto.CosInfoDto)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxCosInfoController.java`
- handlerSummary: 
- authLevel: `mina_bearer_or_legacy`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.mina-anonymous] 会员端 /mina/** 匿名准入；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [aop.idempotent] 并发防重幂等锁（@Idempotent）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L64`、`xhy-common/src/main/java/com/shy/common/annotation/Idempotent.java#L28-L48`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L137`、`xhy-common/src/main/java/com/shy/common/util/IdempotentKeyUtil.java#L35-L246`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| dto | body | com.shy.db.dto.CosInfoDto | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: （空）
- tablesWritten: zp_cos_info, zp_cos_video

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=DML | table=zp_cos_info | operation=zpCosInfoMapper.insert(zpCosInfo) | branch=L70 if (imgSuffix != null) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CosInfoServiceImpl.java#L83 | via=InsertMapper.insert
- #2 | kind=write | sqlOp=DML | table=zp_cos_video | operation=zpCosVideoMapper.insert(video) | branch=L85 if (Arrays.asList(FileUtils.VIDEO_SUFFIXES).contains(imgSuffix.toUpperCase())) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CosInfoServiceImpl.java#L97 | via=InsertMapper.insert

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
- 表 zp_cos_info ← operation=zpCosInfoMapper.insert(zpCosInfo) callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CosInfoServiceImpl.java#L83；branch=L70 if (imgSuffix != null)
- 表 zp_cos_video ← operation=zpCosVideoMapper.insert(video) callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CosInfoServiceImpl.java#L97；branch=L85 if (Arrays.asList(FileUtils.VIDEO_SUFFIXES).contains(imgSuffix.toUpperCase()))

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 2 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxCosInfoController sig=insertCosInfo(com.shy.db.dto.CosInfoDto) file=xhy-api/src/main/java/com/shy/wx/controller/WxCosInfoController.java#L19-L24 incomingBranch=None
```java
  19:     @PostMapping("/insertCosInfo")
  20:     @Idempotent(uniqSufIdx = {0})
  21:     public Object insertCosInfo(@RequestBody @Valid CosInfoDto dto) {
  22:         cosInfoService.insertCosInfo(dto);
  23:         return ResponseUtil.ok();
  24:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.CosInfoServiceImpl sig=insertCosInfo(com.shy.db.dto.CosInfoDto) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CosInfoServiceImpl.java#L64-L101 incomingBranch=None
```java
  64:     @Override
  65:     public void insertCosInfo(CosInfoDto dto) {
  66:         String cosUrl = getCosPath(dto.getUrl());
  67:         if (cosUrl != null) {
  68:             //获取图片文件扩展名
  69:             String imgSuffix = FileUtils.checkFileTypeByUrl(cosUrl);
  70:             if (imgSuffix != null) {
  71:                 ZpCosInfo zpCosInfo = new ZpCosInfo();
  72:                 BeanUtil.copyProperties(dto, zpCosInfo);
  73:                 zpCosInfo.setUrl(cosUrl);
  74:                 zpCosInfo.setResourceType(FileUtils.getResourceTypeByUrl(cosUrl));
  75:                 zpCosInfo.setUrlHash(cosUrl.hashCode());
  76:                 Date nowTime = new Date();
  77:                 zpCosInfo.setCreateTime(nowTime);
  78:                 zpCosInfo.setUpdateTime(nowTime);
  79:                 zpCosInfo.setSuffix(imgSuffix);
  80:                 if (zpCosInfo.getLastModified() == null) {
  81:                     zpCosInfo.setLastModified(nowTime);
  82:                 }
  83:                 zpCosInfoMapper.insert(zpCosInfo);
  84: 
  85:                 if (Arrays.asList(FileUtils.VIDEO_SUFFIXES).contains(imgSuffix.toUpperCase())) {
  86:                     ZpCosVideo video = new ZpCosVideo();
  87:                     BeanUtil.copyProperties(dto, video);
  88:                     video.setUrl(cosUrl);
  89:                     video.setResourceType(FileTypeEnum.VIDEO.getType());
  90:                     video.setUrlHash(cosUrl.hashCode());
  91:                     video.setSuffix(imgSuffix);
  92:                     video.setCreateTime(nowTime);
  93:                     video.setUpdateTime(nowTime);
  94:                     if (video.getLastModified() == null) {
  95:                         video.setLastModified(nowTime);
  96:                     }
  97:                     zpCosVideoMapper.insert(video);
  98:                 }
  99:             }
 100:         }
 101:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.CosInfoServiceImpl sig=getCosPath(java.lang.String) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CosInfoServiceImpl.java#L309-L318 incomingBranch=None
```java
 309:     private String getCosPath(String url) {
 310:         if (CommonUtil.isBlank(url) || !url.contains("shy/")) {
 311:             return null;
 312:         }
 313: 
 314:         if (url.startsWith("shy/")) {
 315:             return url;
 316:         }
 317:         return url.substring(url.indexOf("shy/"));
 318:     }
```

### [4] role=other depth=2 class=com.shy.common.util.FileUtils sig=checkFileTypeByUrl(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/FileUtils.java#L80-L91 incomingBranch=L67 if (cosUrl != null)
```java
  80:     /**
  81:      * 检查文件类型，如果是则返回文件的后缀(扩展名)
  82:      *
  83:      * @param url      例 ： shy/261/chamber/c59e3c3d8145409ea2ba54eaedb961f2_guide.PCP
  84:      * @return 文件后缀
  85:      */
  86:     public static String checkFileTypeByUrl(String url) {
  87:         if (StringUtils.isBlank(url) || !url.contains(".")) {
  88:             return null;
  89:         }
  90:         return getExt(url);
  91:     }
```

### [5] role=other depth=2 class=com.shy.common.util.FileUtils sig=getResourceTypeByUrl(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/FileUtils.java#L93-L108 incomingBranch=L70 if (imgSuffix != null)
```java
  93:     /**
  94:      * 获取文件类型
  95:      * @param url      例 ： shy/261/chamber/c59e3c3d8145409ea2ba54eaedb961f2_guide.PCP
  96:      * @return 文件后缀
  97:      */
  98:     public static Integer getResourceTypeByUrl(String url) {
  99:         String suffix = checkFileTypeByUrl(url);
 100:         if(suffix != null){
 101:             if(Arrays.asList(FileUtils.IMG_SUFFIXES).contains(suffix.toUpperCase())){
 102:                 return FileTypeEnum.IMAGE.getType();
 103:             }else if(Arrays.asList(FileUtils.VIDEO_SUFFIXES).contains(suffix.toUpperCase())){
 104:                 return FileTypeEnum.VIDEO.getType();
 105:             }
 106:         }
 107:         return FileTypeEnum.OTHER.getType();
 108:     }
```

### [6] role=other depth=3 class=com.shy.common.util.FileUtils sig=getExt(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/FileUtils.java#L110-L113 incomingBranch=L67 if (cosUrl != null)
```java
 110:     public static String getExt(String url) {
 111:         int index = url.lastIndexOf('.') + 1;
 112:         return url.substring(index);
 113:     }
```
