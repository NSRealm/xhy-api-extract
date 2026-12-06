# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::fddefeb53dd05c94`
- routeId: `fddefeb53dd05c94`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/mms/form/signTemplate`
- resolvedPath: `/mms/form/signTemplate`
- controller: `MmsFormController`
- handlerSignature: `com.shy.mms.controller.MmsFormController#signTemplate(java.lang.Integer,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/mms/controller/MmsFormController.java`
- handlerSummary: 读取模板签署的承诺书模板
- authLevel: `bearer_token_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | query | java.lang.Integer | True |  |  |
| fieldId | query | java.lang.Long | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（7 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L148`、`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L150`、`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L151`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_form_field
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3480 | via=dao-method-heuristic

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(shId == null || fieldId == null,"参数错误") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L148
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(field == null,"字段不存在") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L150
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(!FormFieldTypeEnum.TEMPLATE_SIGN.getCode().equals(field.getParamType()),"字段不是模板签署") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L151
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(StringUtils.isBlank(templateUrl),"请先配置承诺书模板") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L138
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(!XhyStorageUrlUtils.isTrustedStorageUrl(templateUrl),"承诺书模板加载失败，请联系管理员") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L139
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(bytes == null || bytes.length == 0 || bytes.length > MAX_TEMPLATE_BYTES,"承诺书模板加载失败，请联系管理员") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L142
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L571 if (StringUtils.isBlank(filePath)) | snippet=new ValidateException("获取图片字节数组失败！") | ev=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L572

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
- 0, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.mms.controller.MmsFormController sig=signTemplate(java.lang.Integer,java.lang.Long) file=xhy-api/src/main/java/com/shy/mms/controller/MmsFormController.java#L61-L65 incomingBranch=None
```java
  61:     @Operation(summary="读取模板签署的承诺书模板")
  62:     @GetMapping("/signTemplate")
  63:     public Object signTemplate(@RequestParam Integer shId, @RequestParam Long fieldId) {
  64:         return ResponseUtil.ok(formSignService.getSignTemplate(shId, fieldId));
  65:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.FormSignServiceImpl sig=getSignTemplate(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L61-L65 incomingBranch=None
```java
  61:     @Override
  62:     public String getSignTemplate(Integer shId, Long fieldId) {
  63:         XhyFormField field = loadSignField(shId, fieldId);
  64:         return replaceSignerForPreview(readSanitizedTemplate(field));
  65:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.FormSignServiceImpl sig=loadSignField(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L147-L153 incomingBranch=None
```java
 147:     private XhyFormField loadSignField(Integer shId, Long fieldId) {
 148:         AssertUtils.error(shId == null || fieldId == null, "参数错误");
 149:         XhyFormField field = formService.getFieldById(fieldId, shId);
 150:         AssertUtils.error(field == null, "字段不存在");
 151:         AssertUtils.error(!FormFieldTypeEnum.TEMPLATE_SIGN.getCode().equals(field.getParamType()), "字段不是模板签署");
 152:         return field;
 153:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.FormSignServiceImpl sig=replaceSignerForPreview(java.lang.String) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L117-L131 incomingBranch=None
```java
 117:     /**
 118:      * 预览用：把签名区图片换成「【签名区】」文案，编辑器/填写页能看到位置，且不会因为占位图失效显示破图。
 119:      * 合成 PDF 走的是原始模板，不受这里影响。
 120:      */
 121:     private String replaceSignerForPreview(String html) {
 122:         Document document = Jsoup.parseBodyFragment(html);
 123:         document.outputSettings().prettyPrint(false);
 124:         for (Element image : document.select(SIGNATURE_SELECTOR)) {
 125:             Element token = new Element("span");
 126:             token.attr("style", "display: inline-block; min-width: 160px; border-bottom: 1px solid #333333; text-align: center;");
 127:             token.text(PREVIEW_SIGN_TOKEN);
 128:             image.replaceWith(token);
 129:         }
 130:         return document.body().html();
 131:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.FormSignServiceImpl sig=readSanitizedTemplate(com.shy.db.entity.XhyFormField) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L133-L145 incomingBranch=None
```java
 133:     /**
 134:      * 读取模板 HTML 并做白名单过滤（不做缓存，每次按字段当前配置读取）。
 135:      */
 136:     private String readSanitizedTemplate(XhyFormField field) {
 137:         String templateUrl = field.getFormParamLimit() == null ? null : field.getFormParamLimit().getSignTemplateUrl();
 138:         AssertUtils.error(StringUtils.isBlank(templateUrl), "请先配置承诺书模板");
 139:         AssertUtils.error(!XhyStorageUrlUtils.isTrustedStorageUrl(templateUrl), "承诺书模板加载失败，请联系管理员");
 140: 
 141:         byte[] bytes = cosClientUtils.getFileBytesFromUrl(templateUrl);
 142:         AssertUtils.error(bytes == null || bytes.length == 0 || bytes.length > MAX_TEMPLATE_BYTES,
 143:                 "承诺书模板加载失败，请联系管理员");
 144:         return sanitize(new String(bytes, StandardCharsets.UTF_8));
 145:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getFieldById(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3473-L3481 incomingBranch=None
```java
3473:     @Override
3474:     public XhyFormField getFieldById(Long fieldId, Integer shId) {
3475:         if (fieldId == null || shId == null) {
3476:             return null;
3477:         }
3478:         ZPExample example = new ZPExample(XhyFormField.class);
3479:         example.or().andEqualTo("id", fieldId).andEqualTo("shId", shId);
3480:         return fieldMapper.selectByExampleLimitOne(example);
3481:     }
```

### [7] role=other depth=3 class=com.shy.common.util.XhyStorageUrlUtils sig=isTrustedStorageUrl(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/XhyStorageUrlUtils.java#L34-L50 incomingBranch=None
```java
  34:     public static boolean isTrustedStorageUrl(String url) {
  35:         if (StringUtils.isBlank(url)) {
  36:             return false;
  37:         }
  38:         try {
  39:             URI uri = URI.create(url.trim());
  40:             String host = StringUtils.lowerCase(uri.getHost(), Locale.ROOT);
  41:             String path = StringUtils.defaultString(uri.getPath());
  42:             return "https".equalsIgnoreCase(uri.getScheme())
  43:                     && uri.getUserInfo() == null
  44:                     && (uri.getPort() == -1 || uri.getPort() == 443)
  45:                     && TRUSTED_HOSTS.contains(host)
  46:                     && path.contains("/shy/");
  47:         } catch (Exception e) {
  48:             return false;
  49:         }
  50:     }
```

### [8] role=component depth=3 class=com.shy.common.util.COSClientUtils sig=getFileBytesFromUrl(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L557-L559 incomingBranch=None
```java
 557:     public byte[] getFileBytesFromUrl(String filePath) {
 558:         return getFileBytesFromUrl(filePath, Long.MAX_VALUE);
 559:     }
```

### [9] role=service depth=3 class=com.shy.db.service.impl.FormSignServiceImpl sig=sanitize(java.lang.String) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L212-L246 incomingBranch=None
```java
 212:     /**
 213:      * Jsoup 白名单过滤：模板由富文本编辑器产出，只保留排版标签与安全样式。
 214:      */
 215:     private String sanitize(String html) {
 216:         if (StringUtils.isBlank(html)) {
 217:             return "";
 218:         }
 219:         Safelist safelist = Safelist.none()
 220:                 .addTags("a", "article", "b", "blockquote", "br", "caption", "col", "colgroup",
 221:                         "div", "em", "font", "h1", "h2", "h3", "h4", "h5", "h6", "header", "hr",
 222:                         "i", "img", "li", "ol", "p", "section", "span", "strong", "sub", "sup",
 223:                         "table", "tbody", "td", "tfoot", "th", "thead", "tr", "u", "ul")
 224:                 .addAttributes(":all", "align", "class", "data-id", "data-ratio", "data-role", "data-tools",
 225:                         "data-w", "data-width", "data-xhy-signature", "dir", "id", "label", "style", "title")
 226:                 .addAttributes("a", "download", "href", "target")
 227:                 .addAttributes("col", "span", "width")
 228:                 .addAttributes("img", "alt", "height", "src", "width")
 229:                 .addAttributes("ol", "start", "type")
 230:                 .addAttributes("table", "border", "cellpadding", "cellspacing", "height", "width")
 231:                 .addAttributes("td", "colspan", "height", "rowspan", "valign", "width")
 232:                 .addAttributes("th", "colspan", "height", "rowspan", "valign", "width")
 233:                 .addAttributes("ul", "type")
 234:                 .addProtocols("a", "href", "http", "https", "mailto", "tel")
 235:                 .addProtocols("img", "src", "http", "https");
 236: 
 237:         String cleaned = Jsoup.clean(html, "", safelist, new Document.OutputSettings().prettyPrint(false));
 238:         Document document = Jsoup.parseBodyFragment(cleaned);
 239:         document.outputSettings().prettyPrint(false);
 240:         for (Element element : document.getAllElements()) {
 241:             if (element.hasAttr("style") && UNSAFE_STYLE_PATTERN.matcher(element.attr("style")).find()) {
 242:                 element.removeAttr("style");
 243:             }
 244:         }
 245:         return document.body().html();
 246:     }
```

### [10] role=component depth=4 class=com.shy.common.util.COSClientUtils sig=getFileBytesFromUrl(java.lang.String,long) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L561-L608 incomingBranch=None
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

### [11] role=component depth=5 class=com.shy.common.util.COSClientUtils sig=getCosFileBytes(java.lang.String,long) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L682-L711 incomingBranch=None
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

### [12] role=component depth=5 class=com.shy.common.util.COSClientUtils sig=readLimited(java.io.InputStream,long) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L610-L629 incomingBranch=None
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

### [13] role=component depth=6 class=com.shy.common.util.COSClientUtils sig=getKey(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L335-L346 incomingBranch=None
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

### [14] role=component depth=6 class=com.shy.common.util.COSClientUtils sig=getCosClient() file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L142-L144 incomingBranch=None
```java
 142:     private COSClient getCosClient() {
 143:         return cosClient;
 144:     }
```

### [15] role=component depth=7 class=com.shy.common.util.COSClientUtils sig=decodeUtf8Key(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L348-L355 incomingBranch=None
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
