# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::eedbabe8c7fbe268`
- routeId: `eedbabe8c7fbe268`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/mms/form/signCompose`
- resolvedPath: `/mms/form/signCompose`
- controller: `MmsFormController`
- handlerSignature: `com.shy.mms.controller.MmsFormController#signCompose(java.lang.Integer,com.shy.common.dto.FormSignComposeDto,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/mms/controller/MmsFormController.java`
- handlerSummary: 合成模板签署的承诺书 PDF
- authLevel: `bearer_token_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.request-user] @RequestUser 当前登录用户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L20`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestUserResolver.java#L31-L70`、`xhy-common/src/main/java/com/shy/common/annotation/RequestUser.java#L14-L23`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | queryOrForm | java.lang.Integer | True |  |  |
| dto | body | com.shy.common.dto.FormSignComposeDto | True |  |  |
| userId | context | java.lang.Long | False |  | auth.user |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（17 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L69`、`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L71`、`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L74`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L69`、`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L71`、`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L74`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_form_field
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3480 | via=dao-method-heuristic

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(dto == null || dto.getFormId() == null || dto.getFieldId() == null,"参数错误") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L69
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(!Objects.equals(field.getFormId(),dto.getFormId()),"字段不属于该表单") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L71
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(!isOwnedSignatureUrl(signatureUrl,shId,userId),"签名文件无效") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L74
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(signers.size() != 1,"承诺书模板签名区配置错误") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L80
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(pdfBytes == null || pdfBytes.length == 0,"承诺书生成失败，请重试") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L93
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(StringUtils.isBlank(pdfUrl),"承诺书生成失败，请重试") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L95
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(shId == null || fieldId == null,"参数错误") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L148
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(field == null,"字段不存在") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L150
- #9 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(!FormFieldTypeEnum.TEMPLATE_SIGN.getCode().equals(field.getParamType()),"字段不是模板签署") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L151
- #10 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(StringUtils.isBlank(templateUrl),"请先配置承诺书模板") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L138
- #11 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(!XhyStorageUrlUtils.isTrustedStorageUrl(templateUrl),"承诺书模板加载失败，请联系管理员") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L139
- #12 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(bytes == null || bytes.length == 0 || bytes.length > MAX_TEMPLATE_BYTES,"承诺书模板加载失败，请联系管理员") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L142
- #13 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(bytes == null || bytes.length == 0,"承诺书图片读取失败") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L188
- #14 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(bytes.length > MAX_IMAGE_BYTES,"承诺书单张图片不能超过10MB") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L189
- #15 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(totalImageBytes[0] > MAX_TOTAL_IMAGE_BYTES,"承诺书图片合计不能超过30MB") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L191
- #16 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(!XhyStorageUrlUtils.isTrustedStorageUrl(src),"承诺书模板图片地址无效") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L181
- #17 | type=com.shy.common.exception.BizException | via=throw | status=200 | snippet=new BizException("承诺书生成失败，请重试") | ev=xhy-common/src/main/java/com/shy/common/util/HtmlPdfUtils.java#L82
- #18 | type=com.shy.common.exception.BizException | via=throw | status=200 | snippet=new BizException("承诺书生成失败，请重试") | ev=xhy-common/src/main/java/com/shy/common/util/HtmlPdfUtils.java#L68
- #19 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L571 if (StringUtils.isBlank(filePath)) | snippet=new ValidateException("获取图片字节数组失败！") | ev=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L572

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=30 | reason=LLM 源码切片仅保留前 24/30 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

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
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.mms.controller.MmsFormController sig=signCompose(java.lang.Integer,com.shy.common.dto.FormSignComposeDto,java.lang.Long) file=xhy-api/src/main/java/com/shy/mms/controller/MmsFormController.java#L67-L72 incomingBranch=None
```java
  67:     @Operation(summary="合成模板签署的承诺书 PDF")
  68:     @PostMapping("/signCompose")
  69:     public Object signCompose(@RequestParam Integer shId, @RequestBody @Validated FormSignComposeDto dto,
  70:                               @RequestUser Long userId) {
  71:         return ResponseUtil.ok(formSignService.composeSign(dto, shId, userId));
  72:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.FormSignServiceImpl sig=composeSign(com.shy.common.dto.FormSignComposeDto,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L67-L97 incomingBranch=None
```java
  67:     @Override
  68:     public String composeSign(FormSignComposeDto dto, Integer shId, Long userId) {
  69:         AssertUtils.error(dto == null || dto.getFormId() == null || dto.getFieldId() == null, "参数错误");
  70:         XhyFormField field = loadSignField(shId, dto.getFieldId());
  71:         AssertUtils.error(!Objects.equals(field.getFormId(), dto.getFormId()), "字段不属于该表单");
  72: 
  73:         String signatureUrl = StringUtils.trimToEmpty(dto.getSignatureUrl());
  74:         AssertUtils.error(!isOwnedSignatureUrl(signatureUrl, shId, userId), "签名文件无效");
  75: 
  76:         Document fragment = Jsoup.parseBodyFragment(readSanitizedTemplate(field));
  77:         fragment.outputSettings().prettyPrint(false);
  78:         Elements signers = fragment.select(SIGNATURE_SELECTOR);
  79:         // 签名区缺失或重复都说明模板配置有问题，合成前直接拦住
  80:         AssertUtils.error(signers.size() != 1, "承诺书模板签名区配置错误");
  81: 
  82:         long[] totalImageBytes = {0L};
  83:         signers.first().attr("src", toDataUri(signatureUrl, totalImageBytes));
  84:         signers.first().attr("style", "max-width: 220px; max-height: 90px;");
  85:         embedTemplateImages(fragment, totalImageBytes);
  86: 
  87:         // 模板片段本身没有字体声明，PDF 渲染器默认字体不含中文会显示成 #，统一兜底中文字体
  88:         Document document = Jsoup.parse(buildPdfHtml(fragment.body().html()));
  89:         document.outputSettings().prettyPrint(false);
  90: 
  91:         float height = HtmlPdfUtils.measureSimpleDocumentHeight(document, PAGE_WIDTH_PX, MAX_PAGE_HEIGHT_PX);
  92:         byte[] pdfBytes = HtmlPdfUtils.renderSimple(document, PAGE_WIDTH_PX, Math.max(MIN_PAGE_HEIGHT_PX, height));
  93:         AssertUtils.error(pdfBytes == null || pdfBytes.length == 0, "承诺书生成失败，请重试");
  94:         String pdfUrl = cosClientUtils.uploadFile(pdfBytes, shId, CosFilePathEnum.PDF, FileSuffixEnum.PDF);
  95:         AssertUtils.error(StringUtils.isBlank(pdfUrl), "承诺书生成失败，请重试");
  96:         return pdfUrl;
  97:     }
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

### [4] role=service depth=2 class=com.shy.db.service.impl.FormSignServiceImpl sig=isOwnedSignatureUrl(java.lang.String,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L155-L170 incomingBranch=None
```java
 155:     /**
 156:      * 签名图必须属于当前用户：upload 目录规则为 shy/{shId}/sign/{userId}/ 或小程序签名页的
 157:      * shy/{shId}/activity/{userId}/，两条路径都要求带当前用户目录。
 158:      */
 159:     private boolean isOwnedSignatureUrl(String url, Integer shId, Long userId) {
 160:         if (!XhyStorageUrlUtils.isTrustedStorageUrl(url) || shId == null || userId == null) {
 161:             return false;
 162:         }
 163:         try {
 164:             String path = StringUtils.defaultString(java.net.URI.create(url).getPath());
 165:             return path.contains("/shy/" + shId + "/sign/" + userId + "/")
 166:                     || path.contains("/shy/" + shId + "/activity/" + userId + "/");
 167:         } catch (Exception e) {
 168:             return false;
 169:         }
 170:     }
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

### [6] role=service depth=2 class=com.shy.db.service.impl.FormSignServiceImpl sig=toDataUri(java.lang.String,long[]) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L186-L200 incomingBranch=None
```java
 186:     private String toDataUri(String url, long[] totalImageBytes) {
 187:         byte[] bytes = cosClientUtils.getFileBytesFromUrl(url);
 188:         AssertUtils.error(bytes == null || bytes.length == 0, "承诺书图片读取失败");
 189:         AssertUtils.error(bytes.length > MAX_IMAGE_BYTES, "承诺书单张图片不能超过10MB");
 190:         totalImageBytes[0] += bytes.length;
 191:         AssertUtils.error(totalImageBytes[0] > MAX_TOTAL_IMAGE_BYTES, "承诺书图片合计不能超过30MB");
 192: 
 193:         String ext = StringUtils.defaultString(Base64FileUtils.getExtByFileHeader(bytes)).toLowerCase(Locale.ROOT);
 194:         // openhtmltopdf 对 webp 支持不稳，统一转 jpg
 195:         if (".webp".equals(ext)) {
 196:             bytes = WebpUtil.webp2Jpg(bytes, "jpg");
 197:             ext = ".jpg";
 198:         }
 199:         return "data:" + imageMimeType(ext) + ";base64," + Base64.getEncoder().encodeToString(bytes);
 200:     }
```

### [7] role=service depth=2 class=com.shy.db.service.impl.FormSignServiceImpl sig=embedTemplateImages(org.jsoup.nodes.Document,long[]) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L172-L184 incomingBranch=None
```java
 172:     /**
 173:      * 模板图片转 data URI：PDF 渲染器不联网取图，远程图会丢。
 174:      */
 175:     private void embedTemplateImages(Document document, long[] totalImageBytes) {
 176:         for (Element image : document.select("img[src]")) {
 177:             String src = image.attr("src");
 178:             if (StringUtils.isBlank(src) || src.startsWith("data:")) {
 179:                 continue;
 180:             }
 181:             AssertUtils.error(!XhyStorageUrlUtils.isTrustedStorageUrl(src), "承诺书模板图片地址无效");
 182:             image.attr("src", toDataUri(src, totalImageBytes));
 183:         }
 184:     }
```

### [8] role=service depth=2 class=com.shy.db.service.impl.FormSignServiceImpl sig=buildPdfHtml(java.lang.String) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L99-L115 incomingBranch=None
```java
  99:     /**
 100:      * 包一层带中文字体的完整 HTML：openhtmltopdf 的默认字体不含中文字形，
 101:      * 不声明字体时中文会渲染成 #，这里统一使用已经注册的宋体/微软雅黑别名。
 102:      */
 103:     private String buildPdfHtml(String bodyHtml) {
 104:         return "<!DOCTYPE html><html><head><meta charset=\"UTF-8\"/>"
 105:                 + "<style>"
 106:                 + "body{font-family:'xhy-simfang','宋体','微软雅黑',sans-serif;"
 107:                 + "font-size:14px;line-height:1.8;margin:0;padding:0;}"
 108:                 + "h1,h2,h3,h4,h5,h6{font-weight:bold;}"
 109:                 + "img{max-width:100%;}"
 110:                 + "table{border-collapse:collapse;}"
 111:                 + "td,th{padding:4px;}"
 112:                 + "</style></head><body>"
 113:                 + bodyHtml
 114:                 + "</body></html>";
 115:     }
```

### [9] role=other depth=2 class=com.shy.common.util.HtmlPdfUtils sig=measureSimpleDocumentHeight(org.jsoup.nodes.Document,float,float) file=xhy-common/src/main/java/com/shy/common/util/HtmlPdfUtils.java#L72-L84 incomingBranch=None
```java
  72:     /** 轻量高度测量，与 renderSimple 使用同一套字体。 */
  73:     public static float measureSimpleDocumentHeight(Document document, float pageWidthPx, float maxPageHeightPx) {
  74:         try (PdfBoxRenderer renderer = createSimpleBuilder(document, pageWidthPx, maxPageHeightPx)
  75:                 .buildPdfRenderer()) {
  76:             renderer.layout();
  77:             Box box = renderer.getRootBox();
  78:             int dotsPerPixel = renderer.getSharedContext().getDotsPerPixel();
  79:             return (box.getAbsY() + box.getHeight()) / (float) dotsPerPixel;
  80:         } catch (Exception e) {
  81:             log.error("承诺书PDF高度计算失败", e);
  82:             throw new BizException("承诺书生成失败，请重试");
  83:         }
  84:     }
```

### [10] role=other depth=2 class=com.shy.common.util.HtmlPdfUtils sig=renderSimple(org.jsoup.nodes.Document,float,float) file=xhy-common/src/main/java/com/shy/common/util/HtmlPdfUtils.java#L56-L70 incomingBranch=None
```java
  56:     /**
  57:      * 轻量渲染：只注册少量中文字体别名。
  58:      * 默认 render 会为 20 多个别名逐个注册字体，每次都要解析字体文件，模板签署这类短文档会明显变慢。
  59:      */
  60:     public static byte[] renderSimple(Document document, float pageWidthPx, float pageHeightPx) {
  61:         try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
  62:             PdfRendererBuilder builder = createSimpleBuilder(document, pageWidthPx, pageHeightPx);
  63:             builder.toStream(outputStream);
  64:             builder.run();
  65:             return outputStream.toByteArray();
  66:         } catch (Exception e) {
  67:             log.error("承诺书PDF生成失败", e);
  68:             throw new BizException("承诺书生成失败，请重试");
  69:         }
  70:     }
```

### [11] role=component depth=2 class=com.shy.common.util.COSClientUtils sig=uploadFile(byte[],java.lang.Integer,com.shy.common.enums.CosFilePathEnum,com.shy.common.enums.FileSuffixEnum) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1112-L1121 incomingBranch=None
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

### [12] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getFieldById(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3473-L3481 incomingBranch=None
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

### [13] role=other depth=3 class=com.shy.common.util.XhyStorageUrlUtils sig=isTrustedStorageUrl(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/XhyStorageUrlUtils.java#L34-L50 incomingBranch=None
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

### [14] role=component depth=3 class=com.shy.common.util.COSClientUtils sig=getFileBytesFromUrl(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L557-L559 incomingBranch=None
```java
 557:     public byte[] getFileBytesFromUrl(String filePath) {
 558:         return getFileBytesFromUrl(filePath, Long.MAX_VALUE);
 559:     }
```

### [15] role=service depth=3 class=com.shy.db.service.impl.FormSignServiceImpl sig=sanitize(java.lang.String) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L212-L246 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [16] role=other depth=3 class=com.shy.common.util.Base64FileUtils sig=getExtByFileHeader(byte[]) file=xhy-common/src/main/java/com/shy/common/util/Base64FileUtils.java#L176-L226 incomingBranch=None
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

### [17] role=other depth=3 class=com.shy.common.util.WebpUtil sig=webp2Jpg(byte[],java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/WebpUtil.java#L22-L43 incomingBranch=L195 if (".webp".equals(ext))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=3 class=com.shy.db.service.impl.FormSignServiceImpl sig=imageMimeType(java.lang.String) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormSignServiceImpl.java#L202-L210 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=other depth=3 class=com.shy.common.util.HtmlPdfUtils sig=createSimpleBuilder(org.jsoup.nodes.Document,float,float) file=xhy-common/src/main/java/com/shy/common/util/HtmlPdfUtils.java#L86-L97 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=other depth=3 class=com.shy.common.util.UUIDGen sig=getUUID() file=xhy-common/src/main/java/com/shy/common/util/UUIDGen.java#L16-L18 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=component depth=3 class=com.shy.common.util.COSClientUtils sig=uploadFile(byte[],java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L273-L296 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=component depth=4 class=com.shy.common.util.COSClientUtils sig=getFileBytesFromUrl(java.lang.String,long) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L561-L608 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=other depth=4 class=com.shy.common.util.Base64FileUtils sig=resolveOoxmlType(byte[]) file=xhy-common/src/main/java/com/shy/common/util/Base64FileUtils.java#L228-L240 incomingBranch=L212 if (hex.startsWith("504b0304") || hex.startsWith("504b0506") || hex.startsWith("504b0708")|| hex.startsW...)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=other depth=4 class=com.shy.common.util.Base64FileUtils sig=resolveOleType(byte[]) file=xhy-common/src/main/java/com/shy/common/util/Base64FileUtils.java#L242-L254 incomingBranch=L222 if (hex.startsWith("d0cf11e0a1b11ae1"))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
