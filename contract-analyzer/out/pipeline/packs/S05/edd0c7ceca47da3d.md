# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::edd0c7ceca47da3d`
- routeId: `edd0c7ceca47da3d`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/${minaCp.name}/wx/cert/certPdf`
- resolvedPath: `/mina/wx/cert/certPdf`
- controller: `WxCertController`
- handlerSignature: `com.shy.wx.controller.WxCertController#certPdf(java.lang.Integer,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxCertController.java`
- handlerSummary: 获取证书pdf版
- authLevel: `mina_bearer_or_legacy`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.mina-anonymous] 会员端 /mina/** 匿名准入；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [aop.idempotent] 并发防重幂等锁（@Idempotent）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L64`、`xhy-common/src/main/java/com/shy/common/annotation/Idempotent.java#L28-L48`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L137`、`xhy-common/src/main/java/com/shy/common/util/IdempotentKeyUtil.java#L35-L246`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | query | java.lang.Integer | True |  |  |
| memberCertId | query | java.lang.Long | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（3 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertImportExportServiceImpl.java#L422`、`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertImportExportServiceImpl.java#L425`、`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertImportExportServiceImpl.java#L440`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: zp_member_cert
- tablesWritten: zp_member_cert

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=DML | table=zp_member_cert | operation=memberCertMapper.updateByPrimaryKeySelective(memberCert) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertImportExportServiceImpl.java#L445 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #2 | kind=read | sqlOp=SELECT | table=zp_member_cert | operation=memberCertMapper.selectByPrimaryKey(mcId) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L151 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L421 if (memberCert == null || !memberCert.getShId().equals(shId)) | snippet=new ValidateException("参数错误！") | ev=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertImportExportServiceImpl.java#L422
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L424 if (StringUtils.isBlank(memberCert.getCertImg())) | snippet=new ValidateException("尚未生成电子版证书图片！") | ev=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertImportExportServiceImpl.java#L425
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L439 if (pdf.length == 0) | snippet=new ValidateException("证书生成失败！") | ev=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertImportExportServiceImpl.java#L440

### transactions（事务边界）
- tx#1 annotation=DataSource | src=@DataSource(DataSourceType.WRITE) | classFqn=com.shy.db.service.impl.CertServiceImpl | method=getCertPdf(java.lang.Integer,java.lang.Long) | evidence=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L675

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=getLock | snippet=redisUtil.getLock(key) | evidence=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertImportExportServiceImpl.java#L432
- ev#2 owner=org.redisson.api.RedissonClient | method=getLock | snippet=redissonClient.getLock(key) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L651

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 zp_member_cert ← operation=memberCertMapper.updateByPrimaryKeySelective(memberCert) callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertImportExportServiceImpl.java#L445

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 0 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxCertController sig=certPdf(java.lang.Integer,java.lang.Long) file=xhy-api/src/main/java/com/shy/wx/controller/WxCertController.java#L361-L367 incomingBranch=None
```java
 361:     @GetMapping("certPdf")
 362:     @Idempotent(uniqSufIdx = {1})
 363:     @Operation(summary = "获取证书pdf版")
 364:     public Object certPdf(@RequestParam Integer shId,@RequestParam Long memberCertId){
 365:         String certPdf = certService.getCertPdf(shId, memberCertId);
 366:         return ResponseUtil.ok(certPdf);
 367:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.CertServiceImpl sig=getCertPdf(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L674-L678 incomingBranch=None
```java
 674:     @Override
 675:     @DataSource(DataSourceType.WRITE)
 676:     public String getCertPdf(Integer shId, Long memberCertId) {
 677:         return memberCertImportExportService.getCertPdf(shId, memberCertId);
 678:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.MemberCertImportExportServiceImpl sig=getCertPdf(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertImportExportServiceImpl.java#L418-L451 incomingBranch=None
```java
 418:     @Override
 419:     public String getCertPdf(Integer shId, Long memberCertId) {
 420:         ZpMemberCert memberCert = memberCertService.getMemberCertByMcId(memberCertId);
 421:         if (memberCert == null || !memberCert.getShId().equals(shId)) {
 422:             throw new ValidateException("参数错误！");
 423:         }
 424:         if (StringUtils.isBlank(memberCert.getCertImg())) {
 425:             throw new ValidateException("尚未生成电子版证书图片！");
 426:         }
 427:         long cosFileSize = cosClientUtils.getCosObjectContentLength(memberCert.getCertPdf());
 428:         if (cosFileSize > 0) {
 429:             return memberCert.getCertPdf();
 430:         }
 431:         String key = "cert_pdf_gen:" + memberCertId;
 432:         RLock lock = redisUtil.getLock(key);
 433:         try {
 434:             lock.lock();
 435:             List<byte[]> bytes = Arrays.stream(memberCert.getCertImg().split(","))
 436:                     .map(cosClientUtils::getFileBytesFromUrl)
 437:                     .filter(Objects::nonNull).collect(Collectors.toList());
 438:             byte[] pdf = PdfUtils.imageBytesToPdf(bytes);
 439:             if (pdf.length == 0) {
 440:                 throw new ValidateException("证书生成失败！");
 441:             }
 442:             String file = cosClientUtils.uploadFile(pdf, shId, CosFilePathEnum.CERT, FileSuffixEnum.PDF);
 443:             memberCert.setCertPdf(file);
 444:             memberCert.setUpdateTime(new Date());
 445:             memberCertMapper.updateByPrimaryKeySelective(memberCert);
 446:         }finally {
 447:             lock.unlock();
 448:         }
 449: 
 450:         return memberCert.getCertPdf();
 451:     }
```

### [4] role=service depth=3 class=com.shy.db.service.impl.MemberCertServiceImpl sig=getMemberCertByMcId(java.lang.Long) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L149-L152 incomingBranch=None
```java
 149:     @Override
 150:     public ZpMemberCert getMemberCertByMcId(Long mcId) {
 151:         return memberCertMapper.selectByPrimaryKey(mcId);
 152:     }
```

### [5] role=component depth=3 class=com.shy.common.util.COSClientUtils sig=getCosObjectContentLength(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1265-L1282 incomingBranch=None
```java
1265:     /**
1266:      * 仅查询 COS 对象 Content-Length（HEAD 元数据），不下载对象正文。非本桶 /shy/ 资源返回 -1。
1267:      */
1268:     public long getCosObjectContentLength(String url) {
1269:         if (StringUtils.isBlank(url) || !url.contains("/shy/")) {
1270:             return -1L;
1271:         }
1272:         try {
1273:             String key = getKey(url);
1274:             ObjectMetadata metadata = getCosClient().getObjectMetadata(config.getCosBucket(), key);
1275:             if (metadata != null) {
1276:                 return metadata.getContentLength();
1277:             }
1278:         } catch (Exception e) {
1279:             logger.debug("getCosObjectContentLength fail url={}", url, e);
1280:         }
1281:         return -1L;
1282:     }
```

### [6] role=other depth=3 class=com.shy.common.util.RedisUtil sig=getLock(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L645-L652 incomingBranch=None
```java
 645:     /**
 646:      * 获取redis分布式锁
 647:      * @param key
 648:      * @return RLock
 649:      */
 650:     public RLock getLock(String key) {
 651:         return redissonClient.getLock(key);
 652:     }
```

### [7] role=other depth=3 class=com.shy.common.util.PdfUtils sig=imageBytesToPdf(java.util.List) file=xhy-common/src/main/java/com/shy/common/util/PdfUtils.java#L43-L110 incomingBranch=None
```java
  43:     public static byte[] imageBytesToPdf(List<byte[]> imageBytes) {
  44:         ByteArrayOutputStream bos = null;
  45:         PDDocument document = null;
  46:         PDPageContentStream contentStream;
  47: 
  48:         try {
  49:             document = new PDDocument();
  50:             bos = new ByteArrayOutputStream();
  51:             int i = 1;
  52: 
  53:             for (byte[] imageByte : imageBytes) {
  54: 
  55:                 PDImageXObject imageObject = PDImageXObject.createFromByteArray(document, imageByte, "image" + i++);
  56: 
  57:                 float imageHeight = imageObject.getHeight();
  58:                 float imageWidth  = imageObject.getWidth();
  59: 
  60:                 PDPage page = null;
  61:                 if(imageHeight < imageWidth){
  62:                     //横板
  63:                     PDRectangle rectangle = new PDRectangle(PDRectangle.A4.getHeight(), PDRectangle.A4.getWidth());
  64:                     page = new PDPage(rectangle);
  65:                     page.setRotation(90);
  66:                 }else{
  67:                     //竖版
  68:                     page = new PDPage(PDRectangle.A4);
  69:                 }
  70:                 document.addPage(page);
  71: 
  72:                 contentStream = new PDPageContentStream(document, page, PDPageContentStream.AppendMode.APPEND, true);
  73: 
  74:                 float pageHeight = page.getMediaBox().getHeight();
  75:                 float pageWidth = page.getMediaBox().getWidth();
  76: 
  77:                 // 计算宽高比
  78:                 double aspectRatio = imageWidth  / imageHeight;
  79:                 // 计算新尺寸
  80:                 // 计算缩放因子和新尺寸
  81:                 double scaleFactor;
  82:                 float newImageWidth, newImageHeight;
  83:                 if (aspectRatio >= (pageWidth / pageHeight)) {
  84:                     scaleFactor = pageWidth / imageWidth;
  85:                     newImageWidth = pageWidth;
  86:                     newImageHeight = (float) (imageHeight * scaleFactor);
  87:                 } else {
  88:                     scaleFactor = pageHeight / imageHeight;
  89:                     newImageWidth = (float) (imageWidth * scaleFactor);
  90:                     newImageHeight = pageHeight;
  91:                 }
  92: 
  93:                 // 计算图片在页面中的位置
  94:                 float centerX = (pageWidth - newImageWidth) / 2;
  95:                 float centerY = (pageHeight - newImageHeight) / 2;
  96:                 contentStream.drawImage(imageObject, centerX, centerY, newImageWidth, newImageHeight);
  97: 
  98:                 contentStream.setHorizontalScaling(200);
  99:                 IoUtil.close(contentStream);
 100:             }
 101:             document.save(bos);
 102:             return bos.toByteArray();
 103:         } catch (Exception e) {
 104:             log.error(e.getMessage(), e);
 105:             return new byte[0];
 106:         }finally {
 107:             IoUtil.close(document);
 108:             IoUtil.close(bos);
 109:         }
 110:     }
```

### [8] role=component depth=3 class=com.shy.common.util.COSClientUtils sig=uploadFile(byte[],java.lang.Integer,com.shy.common.enums.CosFilePathEnum,com.shy.common.enums.FileSuffixEnum) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1112-L1121 incomingBranch=None
```java
1112:     /**
1113:      * 上传文件，后缀为枚举
1114:      * @param bytes 字节数组
1115:      * @param filePath 文件夹路径
1116:      * @return cos地址
1117:      */
1118:     public String uploadFile(byte[] bytes, Integer shId, CosFilePathEnum filePath, FileSuffixEnum suffix) {
1119:         String fileName = "shy/" + shId + filePath.getPath() + UUIDGen.getUUID() + "." + suffix.getSuffix();
1120:         return uploadFile(bytes, fileName);
1121:     }
```

### [9] role=component depth=4 class=com.shy.common.util.COSClientUtils sig=getKey(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L335-L346 incomingBranch=None
```java
 335:     /**
 336:      * 地址存在中文编码的问题，这里需要解码
 337:      */
 338:     public static String getKey(String cosUrl) {
 339:         if(StrUtil.isBlank(cosUrl)){
 340:             return cosUrl;
 341:         }
 342:         if (cosUrl.startsWith("http") && cosUrl.contains("/shy/")) {
 343:             cosUrl = "shy/" + cosUrl.split("/shy/")[1];
 344:         }
 345:         return decodeUtf8Key(cosUrl.split("\\?")[0]);
 346:     }
```

### [10] role=component depth=4 class=com.shy.common.util.COSClientUtils sig=getCosClient() file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L142-L144 incomingBranch=None
```java
 142:     private COSClient getCosClient() {
 143:         return cosClient;
 144:     }
```

### [11] role=other depth=4 class=com.shy.common.util.UUIDGen sig=getUUID() file=xhy-common/src/main/java/com/shy/common/util/UUIDGen.java#L16-L18 incomingBranch=None
```java
  16:     public static String getUUID() {
  17:         return UUID.randomUUID().toString().replaceAll("-", "");
  18:     }
```

### [12] role=component depth=4 class=com.shy.common.util.COSClientUtils sig=uploadFile(byte[],java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L273-L296 incomingBranch=None
```java
 273:     public String uploadFile(byte[] bytes, String fileName) {
 274:         fileName = CommonUtil.disposeFileName(fileName);
 275:         String backUrl = "";
 276: 
 277:         ObjectMetadata metadata = new ObjectMetadata();
 278: 
 279:         metadata.setContentLength(bytes.length);
 280:         if (fileName.contains("nginx-sync/")) {
 281:             metadata.setCacheControl("no-cache, no-store, must-revalidate");
 282:         }
 283:         PutObjectRequest putObjectRequest = new PutObjectRequest(config.getCosBucket(), fileName,
 284:                 new ByteArrayInputStream(bytes), metadata);
 285: 
 286:         COSClient cc = getCosClient();
 287:         try {
 288:             cc.putObject(putObjectRequest);
 289:             // putObjectResult会返回文件的etag
 290:             return genKey(fileName, 1);
 291:         } catch (CosClientException e) {
 292:             logger.error("", e);
 293:         }
 294: 
 295:         return backUrl;
 296:     }
```

### [13] role=component depth=5 class=com.shy.common.util.COSClientUtils sig=decodeUtf8Key(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L348-L355 incomingBranch=None
```java
 348:     private static String decodeUtf8Key(String key) {
 349:         try {
 350:             return URLDecoder.decode(key, "UTF-8");
 351:         } catch (Exception ex) {
 352:             logger.warn("key 解码失败，继续使用原始 key，key={}", key, ex);
 353:             return key;
 354:         }
 355:     }
```

### [14] role=component depth=5 class=com.shy.common.util.COSClientUtils sig=genKey(java.lang.String,int) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L330-L333 incomingBranch=None
```java
 330:     public String genKey(String fileName, int mediaType) {
 331:         String prefix = mediaType == 1 ? config.getCdnAddress() : config.getVideoCdnAddress();
 332:         return prefix + fileName;
 333:     }
```
