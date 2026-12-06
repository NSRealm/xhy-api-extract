# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::4c1cadbb973a2e4d`
- routeId: `4c1cadbb973a2e4d`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/memberOffer/saveApplyDocTemplate`
- resolvedPath: `/admin/memberOffer/saveApplyDocTemplate`
- controller: `AdminMemberOfferController`
- handlerSignature: `com.shy.admin.controller.AdminMemberOfferController#saveApplyDocTemplate(java.lang.Integer,java.lang.String)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberOfferController.java`
- handlerSummary: 保存申请扫描件模版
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
| shId | context | java.lang.Integer | False |  | tenant.shId |
| docTemplate | queryOrForm | java.lang.String | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（3 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2189`、`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2191`、`xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L572`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2189`、`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2191`、`xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L572`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_global_form_config
- tablesWritten: xhy_form

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=DML | table=xhy_form | operation=formMapper.updateByPrimaryKeySelective(form) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2196 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #2 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L2187 if (StringUtils.isNotBlank(docTemplate)) | snippet=AssertUtils.error(fileBytes == null || fileBytes.length == 0,"模板文件下载失败或文件为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2189
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L2187 if (StringUtils.isNotBlank(docTemplate)) | snippet=AssertUtils.error(!".docx".equalsIgnoreCase(actualExt),"模板格式错误，仅支持 docx 格式文件！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2191
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L571 if (StringUtils.isBlank(filePath)) | snippet=new ValidateException("获取图片字节数组失败！") | ev=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L572

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_form ← operation=formMapper.updateByPrimaryKeySelective(form) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2196

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 0 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminMemberOfferController sig=saveApplyDocTemplate(java.lang.Integer,java.lang.String) file=xhy-api/src/main/java/com/shy/admin/controller/AdminMemberOfferController.java#L267-L272 incomingBranch=None
```java
 267:     @Operation(summary="保存申请扫描件模版")
 268:     @PostMapping("/saveApplyDocTemplate")
 269:     public Object saveApplyDocTemplate(@RequestShId Integer shId,@RequestParam String docTemplate) {
 270:         memberOfferService.saveApplyDocTemplate(shId, docTemplate);
 271:         return ResponseUtil.ok();
 272:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.MemberOfferServiceImpl sig=saveApplyDocTemplate(java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L119-L122 incomingBranch=None
```java
 119:     @Override
 120:     public void saveApplyDocTemplate(Integer shId, String docTemplate) {
 121:         memberOfferApplySpi.saveApplyDocTemplate(shId, docTemplate);
 122:     }
```

### [3] role=service depth=2 class=com.shy.db.member.spi.MemberOfferApplySpiImpl sig=saveApplyDocTemplate(java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferApplySpiImpl.java#L96-L100 incomingBranch=None
```java
  96:     @Override
  97:     public void saveApplyDocTemplate(Integer shId, String docTemplate) {
  98:         XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
  99:         formService.uploadDocTemplate(formConfig.getOfferForm(), docTemplate);
 100:     }
```

### [4] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584 incomingBranch=None
```java
1580:     @Override
1581:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
1582:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
1583:         return formQueryService.getGlobalFormConfig(shId);
1584:     }
```

### [5] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=uploadDocTemplate(java.lang.Long,java.lang.String) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2184-L2197 incomingBranch=None
```java
2184:     @Override
2185:     public void uploadDocTemplate(Long formId, String docTemplate) {
2186:         // 非空时校验模板格式必须为 docx（基于文件内容 magic bytes，非简单后缀判断）
2187:         if (StringUtils.isNotBlank(docTemplate)) {
2188:             byte[] fileBytes = cosClientUtils.getFileBytesFromUrl(docTemplate);
2189:             AssertUtils.error(fileBytes == null || fileBytes.length == 0, "模板文件下载失败或文件为空！");
2190:             String actualExt = Base64FileUtils.getExtByFileHeader(fileBytes);
2191:             AssertUtils.error(!".docx".equalsIgnoreCase(actualExt), "模板格式错误，仅支持 docx 格式文件！");
2192:         }
2193:         XhyForm form = new XhyForm();
2194:         form.setId(formId);
2195:         form.setDocTemplate(docTemplate);
2196:         formMapper.updateByPrimaryKeySelective(form);
2197:     }
```

### [6] role=service depth=4 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39 incomingBranch=None
```java
  35:     @Override
  36:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
  37:         // 与 FormServiceImpl#getGlobalFormConfig 逐字一致
  38:         return formConfigMapper.selectByPrimaryKey(shId);
  39:     }
```

### [7] role=component depth=4 class=com.shy.common.util.COSClientUtils sig=getFileBytesFromUrl(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L557-L559 incomingBranch=L2187 if (StringUtils.isNotBlank(docTemplate))
```java
 557:     public byte[] getFileBytesFromUrl(String filePath) {
 558:         return getFileBytesFromUrl(filePath, Long.MAX_VALUE);
 559:     }
```

### [8] role=other depth=4 class=com.shy.common.util.Base64FileUtils sig=getExtByFileHeader(byte[]) file=xhy-common/src/main/java/com/shy/common/util/Base64FileUtils.java#L176-L226 incomingBranch=L2187 if (StringUtils.isNotBlank(docTemplate))
```java
 176:     /**
 177:      * 通过文件头（magic bytes）判断文件类型
 178:      * 支持多种文件类型：图片、文档、压缩文件等
 179:      *
 180:      * @param bytes 文件字节数组
 181:      * @return 文件后缀，无法识别时返回 null
 182:      */
 183:     public static String getExtByFileHeader(byte[] bytes) {
 184:         if (bytes == null || bytes.length < 4) {
 185:             return null;
 186:         }
 187:         // 仅转换前 MAGIC_HEADER_LEN 字节用于 magic 检测，避免大文件全量转 hex 的内存开销
 188:         byte[] header = bytes.length >= MAGIC_HEADER_LEN ? Arrays.copyOf(bytes, MAGIC_HEADER_LEN) : bytes;
 189:         String hex = Hex.encodeHexString(header).toLowerCase();
 190: 
 191:         // 图片类型
 192:         if (hex.startsWith("ffd8ff")) {
 193:             return Constants.IMG_EXT_JPG;
 194:         }
 195:         if (hex.startsWith("89504e47")) {
 196:             return Constants.IMG_EXT_PNG;
 197:         }
 198:         if (hex.startsWith("47494638")) {
 199:             return Constants.IMG_EXT_GIF;
 200:         }
 201:         if (hex.startsWith("52494646") && hex.length() > 16 && hex.startsWith("57454250", 8)) {
 202:             return Constants.IMG_EXT_WEBP;
 203:         }
 204:         if (hex.startsWith("424d")) {
 205:             return ".bmp";
 206:         }
 207:         if (hex.startsWith("255044462d")) {
 208:             return ".pdf";
 209:         }
 210: 
 211:         // ZIP：504b0304/0506/0708/4c50/3030
 212:         if (hex.startsWith("504b0304") || hex.startsWith("504b0506") || hex.startsWith("504b0708")
 213:                 || hex.startsWith("504b4c50") || hex.startsWith("504b3030")) {
 214:             return resolveOoxmlType(bytes);
 215:         }
 216:         if (hex.startsWith("526172211a0700") || hex.startsWith("526172211a070100")) {
 217:             return ".rar";
 218:         }
 219:         if (hex.startsWith("377abcaf271c")) {
 220:             return ".7z";
 221:         }
 222:         if (hex.startsWith("d0cf11e0a1b11ae1")) {
 223:             return resolveOleType(bytes);
 224:         }
 225:         return null;
 226:     }
```

### [9] role=component depth=5 class=com.shy.common.util.COSClientUtils sig=getFileBytesFromUrl(java.lang.String,long) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L561-L608 incomingBranch=L2187 if (StringUtils.isNotBlank(docTemplate))
```java
 561:     /**
 562:      * 读取文件字节（带大小上限）。
 563:      *
 564:      * <p>导出链路专用：限制单文件大小；HTTP 兜底必须要求 2xx，否则 404 的 XML / 403 的 HTML
 565:      * 会被当正文打进 PDF 或 zip（历史上就是这么污染导出件的）。</p>
 566:      *
 567:      * @param maxBytes 允许的最大字节数，&lt;=0 表示不限制
 568:      */
 569:     public byte[] getFileBytesFromUrl(String filePath, long maxBytes) {
 570:         long limit = maxBytes <= 0 ? Long.MAX_VALUE : maxBytes;
 571:         if (StringUtils.isBlank(filePath)) {
 572:             throw new ValidateException("获取图片字节数组失败！");
 573:         }
 574:         if (!filePath.startsWith("http")) {
 575:             try {
 576:                 byte[] decoded = Base64.decode(filePath);
 577:                 return decoded != null && decoded.length <= limit ? decoded : new byte[0];
 578:             } catch (Exception e) {
 579:                 logger.error("获取图片字节数组失败：{}", filePath);
 580:                 return new byte[0];
 581:             }
 582:         }
 583:         try {
 584:             return getCosFileBytes(URLDecoder.decode(filePath, "UTF-8"), limit);
 585:         }catch (Exception e) {
 586:             try {
 587:                 // COS 兜底直连下载必须带超时：Hutool 便捷方法默认无超时，外部地址不响应会把调用线程挂死
 588:                 HttpResponse response = HttpRequest.get(filePath).timeout(HttpTimeout.FILE_MS).execute();
 589:                 // 非 2xx 一律当失败：错误页内容是 HTML/XML，绝不能当附件或正文使用
 590:                 if (!response.isOk()) {
 591:                     logger.error("兜底下载失败 status={} url={}", response.getStatus(), filePath);
 592:                     return new byte[0];
 593:                 }
 594:                 // 兜底下载必须流式限长：bodyBytes() 会先把整个响应体读进堆，超限判断就形同虚设
 595:                 try (InputStream bodyStream = response.bodyStream()) {
 596:                     byte[] body = readLimited(bodyStream, limit);
 597:                     if (body == null) {
 598:                         logger.error("兜底下载超限，已中止 limit={} url={}", limit, filePath);
 599:                         return new byte[0];
 600:                     }
 601:                     return body;
 602:                 }
 603:             } catch (Exception e1) {
 604:                 logger.error(e1.getMessage());
 605:             }
 606:         }
 607:         return new byte[0];
 608:     }
```

### [10] role=other depth=5 class=com.shy.common.util.Base64FileUtils sig=resolveOoxmlType(byte[]) file=xhy-common/src/main/java/com/shy/common/util/Base64FileUtils.java#L228-L240 incomingBranch=L212 if (hex.startsWith("504b0304") || hex.startsWith("504b0506") || hex.startsWith("504b0708")|| hex.startsW...)
```java
 228:     private static String resolveOoxmlType(byte[] bytes) {
 229:         String content = new String(bytes, 0, Math.min(bytes.length, CONTENT_CHECK_LEN), StandardCharsets.ISO_8859_1);
 230:         if (content.contains("word/")) {
 231:             return ".docx";
 232:         }
 233:         if (content.contains("xl/") || content.contains("worksheets/")) {
 234:             return ".xlsx";
 235:         }
 236:         if (content.contains("ppt/")) {
 237:             return ".pptx";
 238:         }
 239:         return ".zip";
 240:     }
```

### [11] role=other depth=5 class=com.shy.common.util.Base64FileUtils sig=resolveOleType(byte[]) file=xhy-common/src/main/java/com/shy/common/util/Base64FileUtils.java#L242-L254 incomingBranch=L222 if (hex.startsWith("d0cf11e0a1b11ae1"))
```java
 242:     private static String resolveOleType(byte[] bytes) {
 243:         String content = new String(bytes, 0, Math.min(bytes.length, CONTENT_CHECK_LEN), StandardCharsets.ISO_8859_1);
 244:         if (content.contains("Microsoft Office Word")) {
 245:             return ".doc";
 246:         }
 247:         if (content.contains("Microsoft Office Excel") || content.contains("Microsoft Excel")) {
 248:             return ".xls";
 249:         }
 250:         if (content.contains("Microsoft Office PowerPoint") || content.contains("Microsoft PowerPoint")) {
 251:             return ".ppt";
 252:         }
 253:         return null;
 254:     }
```

### [12] role=component depth=6 class=com.shy.common.util.COSClientUtils sig=getCosFileBytes(java.lang.String,long) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L682-L711 incomingBranch=L2187 if (StringUtils.isNotBlank(docTemplate))
```java
 682:     /**
 683:      * COS SDK 读取字节；先看对象元数据长度，超限直接不读，避免把大对象整份拉进堆。
 684:      */
 685:     private byte[] getCosFileBytes(String filePath, long limit) throws IOException {
 686:         String key = getKey(filePath);
 687:         COSClient cosClient = getCosClient();
 688:         COSObject cosObject = cosClient.getObject(config.getCosBucket(), key);
 689:         // 处理下载到的流
 690:         // 这里是直接读取，按实际情况来处理
 691:         byte[] bytes = null;
 692:         try {
 693:             long contentLength = cosObject.getObjectMetadata() == null ? -1
 694:                     : cosObject.getObjectMetadata().getContentLength();
 695:             if (contentLength > limit) {
 696:                 logger.error("COS 对象超限 size={} limit={} key={}", contentLength, limit, key);
 697:                 return new byte[0];
 698:             }
 699:             bytes = IOUtils.toByteArray(cosObject.getObjectContent());
 700:             if (bytes != null && bytes.length > limit) {
 701:                 logger.error("COS 对象实际大小超限 size={} limit={} key={}", bytes.length, limit, key);
 702:                 return new byte[0];
 703:             }
 704:         } catch (IOException e) {
 705:             logger.error(e.getMessage());
 706:         } finally {
 707:             // 用完流之后一定要调用 close()
 708:             cosObject.close();
 709:         }
 710:         return bytes;
 711:     }
```

### [13] role=component depth=6 class=com.shy.common.util.COSClientUtils sig=readLimited(java.io.InputStream,long) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L610-L629 incomingBranch=L2187 if (StringUtils.isNotBlank(docTemplate))
```java
 610:     /**
 611:      * 限长读取流：超过 limit 立即返回 null（不在内存里攒完整响应体）。
 612:      */
 613:     private byte[] readLimited(InputStream in, long limit) throws IOException {
 614:         if (in == null) {
 615:             return new byte[0];
 616:         }
 617:         java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream(8192);
 618:         byte[] buffer = new byte[8192];
 619:         long total = 0;
 620:         int read;
 621:         while ((read = in.read(buffer)) >= 0) {
 622:             total += read;
 623:             if (total > limit) {
 624:                 return null;
 625:             }
 626:             out.write(buffer, 0, read);
 627:         }
 628:         return out.toByteArray();
 629:     }
```

### [14] role=component depth=7 class=com.shy.common.util.COSClientUtils sig=getKey(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L335-L346 incomingBranch=L2187 if (StringUtils.isNotBlank(docTemplate))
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

### [15] role=component depth=7 class=com.shy.common.util.COSClientUtils sig=getCosClient() file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L142-L144 incomingBranch=L2187 if (StringUtils.isNotBlank(docTemplate))
```java
 142:     private COSClient getCosClient() {
 143:         return cosClient;
 144:     }
```

### [16] role=component depth=8 class=com.shy.common.util.COSClientUtils sig=decodeUtf8Key(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L348-L355 incomingBranch=L2187 if (StringUtils.isNotBlank(docTemplate))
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
