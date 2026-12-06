# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::9a02c7ce1cfc31eb`
- routeId: `9a02c7ce1cfc31eb`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/album_photo/update`
- resolvedPath: `/admin/album_photo/update`
- controller: `AdminAlbumPhotoController`
- handlerSignature: `com.shy.admin.controller.AdminAlbumPhotoController#update(com.shy.db.entity.TkAlbumPhoto,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminAlbumPhotoController.java`
- handlerSummary: 
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| photo | modelAttribute | com.shy.db.entity.TkAlbumPhoto | False |  |  |
| shId | context | java.lang.Integer | False |  | tenant.shId |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 443 | json | application/json |  |
| 2 | return | 200 | 0 | json | application/json |  |
| 3 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（2 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumPhotoServiceImpl.java#L315`、`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumPhotoServiceImpl.java#L326`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumPhotoServiceImpl.java#L315`、`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumPhotoServiceImpl.java#L326`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: zp_album, zp_album_photo
- tablesWritten: zp_album, zp_album_photo

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=DML | table=zp_album_photo | operation=photoMapper.updateByPrimaryKeySelective(photo) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumPhotoServiceImpl.java#L181 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #2 | kind=write | sqlOp=DML | table=zp_album | operation=albumMapper.updateByPrimaryKeySelective(album) | branch=L434 if (onlineCount == 0) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumServiceImpl.java#L438 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #3 | kind=read | sqlOp=SELECT | table=zp_album_photo | operation=photoMapper.selectByPrimaryKeyWithTenant(id,shId) | branch=L173 if (shId != null) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumPhotoServiceImpl.java#L313 | via=dao-method-heuristic
- #4 | kind=read | sqlOp=SELECT | table=zp_album | operation=albumMapper.selectByPrimaryKeyWithTenant(albumId,shId) | branch=L176 if (photo.getAlbumId() != null) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumPhotoServiceImpl.java#L324 | via=dao-method-heuristic
- #5 | kind=read | sqlOp=SELECT | table=zp_album_photo | operation=photoMapper.selectCountByExample(example) | branch=L80 if (num == 1 && Integer.valueOf(0).equals(photo.getOnline()) && photo.getAlbumId() != null) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumPhotoServiceImpl.java#L349 | via=SelectCountByExampleMapper.selectCountByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L314 if (photo == null || Objects.equals(photo.getDeleted(),1)) | snippet=new ValidateException("照片不存在！") | ev=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumPhotoServiceImpl.java#L315
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L325 if (album == null || Objects.equals(album.getDeleted(),1)) | snippet=new ValidateException("相册不存在！") | ev=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumPhotoServiceImpl.java#L326

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 zp_album_photo ← operation=photoMapper.updateByPrimaryKeySelective(photo) callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumPhotoServiceImpl.java#L181
- 表 zp_album ← operation=albumMapper.updateByPrimaryKeySelective(album) callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumServiceImpl.java#L438；branch=L434 if (onlineCount == 0)

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 4 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminAlbumPhotoController sig=update(com.shy.db.entity.TkAlbumPhoto,java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminAlbumPhotoController.java#L74-L84 incomingBranch=None
```java
  74:     @PostMapping("/update")
  75:     public Object update(TkAlbumPhoto photo, @RequestShId Integer shId) {
  76:         if (photo.getId() == null) {
  77:             return ResponseUtil.badArgument();
  78:         }
  79:         int num = albumPhotoService.update(photo, shId);
  80:         if (num == 1 && Integer.valueOf(0).equals(photo.getOnline()) && photo.getAlbumId() != null) {
  81:             albumService.updateOnlineWithPhotoCount(photo.getAlbumId());
  82:         }
  83:         return ResponseUtil.ok(num);
  84:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.AlbumPhotoServiceImpl sig=update(com.shy.db.entity.TkAlbumPhoto,java.lang.Integer) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumPhotoServiceImpl.java#L170-L182 incomingBranch=None
```java
 170:     @Override
 171:     public int update(TkAlbumPhoto photo, Integer shId) {
 172:         // 管理端更新前校验照片归属，并强制使用登录租户
 173:         if (shId != null) {
 174:             requirePhoto(photo.getId(), shId);
 175:             // 照片可以改挂相册，目标相册也必须属于当前租户
 176:             if (photo.getAlbumId() != null) {
 177:                 requireAlbum(photo.getAlbumId(), shId);
 178:             }
 179:             photo.setShId(shId);
 180:         }
 181:         return photoMapper.updateByPrimaryKeySelective(photo);
 182:     }
```

### [3] role=service depth=1 class=com.shy.db.service.impl.AlbumServiceImpl sig=updateOnlineWithPhotoCount(java.lang.Integer) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumServiceImpl.java#L431-L440 incomingBranch=L80 if (num == 1 && Integer.valueOf(0).equals(photo.getOnline()) && photo.getAlbumId() != null)
```java
 431:     @Override
 432:     public void updateOnlineWithPhotoCount(Integer albumId) {
 433:         int onlineCount = albumPhotoService.getOnlineCountByAlbumId(albumId);
 434:         if (onlineCount == 0) {
 435:             TkAlbum album = new TkAlbum();
 436:             album.setPublishStatus(0);
 437:             album.setId(albumId);
 438:             albumMapper.updateByPrimaryKeySelective(album);
 439:         }
 440:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.AlbumPhotoServiceImpl sig=requirePhoto(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumPhotoServiceImpl.java#L309-L318 incomingBranch=L173 if (shId != null)
```java
 309:     /**
 310:      * 管理端照片归属校验：必须是当前租户且未删除。
 311:      */
 312:     private TkAlbumPhoto requirePhoto(Integer id, Integer shId) {
 313:         TkAlbumPhoto photo = photoMapper.selectByPrimaryKeyWithTenant(id, shId);
 314:         if (photo == null || Objects.equals(photo.getDeleted(), 1)) {
 315:             throw new ValidateException("照片不存在！");
 316:         }
 317:         return photo;
 318:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.AlbumPhotoServiceImpl sig=requireAlbum(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumPhotoServiceImpl.java#L320-L329 incomingBranch=L176 if (photo.getAlbumId() != null)
```java
 320:     /**
 321:      * 管理端相册归属校验：照片只能挂到当前租户相册下。
 322:      */
 323:     private TkAlbum requireAlbum(Integer albumId, Integer shId) {
 324:         TkAlbum album = albumMapper.selectByPrimaryKeyWithTenant(albumId, shId);
 325:         if (album == null || Objects.equals(album.getDeleted(), 1)) {
 326:             throw new ValidateException("相册不存在！");
 327:         }
 328:         return album;
 329:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.AlbumPhotoServiceImpl sig=getOnlineCountByAlbumId(java.lang.Integer) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/AlbumPhotoServiceImpl.java#L345-L350 incomingBranch=L80 if (num == 1 && Integer.valueOf(0).equals(photo.getOnline()) && photo.getAlbumId() != null)
```java
 345:     @Override
 346:     public int getOnlineCountByAlbumId(Integer albumId) {
 347:         ZPExample example = new ZPExample(TkAlbumPhoto.class);
 348:         example.or().andEqualTo("albumId", albumId).andEqualTo("deleted", 0).andEqualTo("online", 1);
 349:         return photoMapper.selectCountByExample(example);
 350:     }
```
