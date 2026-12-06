# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::62d50b5fbeeceef1`
- routeId: `62d50b5fbeeceef1`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/admin/prize_user/exportResult`
- resolvedPath: `/admin/prize_user/exportResult`
- controller: `AdminActivityPrizeUserController`
- handlerSignature: `com.shy.admin.controller.AdminActivityPrizeUserController#exportResult(java.lang.Integer,java.lang.Integer,java.lang.String)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityPrizeUserController.java`
- handlerSummary: 中奖人员导出
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | context | java.lang.Integer | False |  | tenant.shId |
| activityId | query | java.lang.Integer | True |  |  |
| prizeLevel | query | java.lang.String | False |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（2 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L114`、`xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L114`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L114`、`xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L114`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_member, xhy_sign_up_user, xhy_user, zp_activity_prize, zp_activity_prize_user
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_activity_prize_user | operation=activityPrizeUserMapper.findPrizeUseList(activityId,prizeLevel,shId) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L167 | xmlEvidence=xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/TkActivityPrizeUserMapper.xml#L63-91 | dynamicTags=if
- #2 | kind=read | sqlOp=SELECT | table=zp_activity_prize | operation=activityPrizeUserMapper.findPrizeUseList(activityId,prizeLevel,shId) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L167 | xmlEvidence=xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/TkActivityPrizeUserMapper.xml#L63-91 | dynamicTags=if
- #3 | kind=read | sqlOp=SELECT | table=xhy_user | operation=activityPrizeUserMapper.findPrizeUseList(activityId,prizeLevel,shId) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L167 | xmlEvidence=xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/TkActivityPrizeUserMapper.xml#L63-91 | dynamicTags=if
- #4 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=activityPrizeUserMapper.findPrizeUseList(activityId,prizeLevel,shId) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L167 | xmlEvidence=xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/TkActivityPrizeUserMapper.xml#L63-91 | dynamicTags=if
- #5 | kind=read | sqlOp=SELECT | table=xhy_member | operation=activityPrizeUserMapper.findPrizeUseList(activityId,prizeLevel,shId) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L167 | xmlEvidence=xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/TkActivityPrizeUserMapper.xml#L63-91 | dynamicTags=if

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L113 if (prizeUseList.isEmpty()) | snippet=new ValidateException("暂无数据可导出！") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L114
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L113 if (needHead && headers == null && clazz == null) | snippet=new ValidateException("excel表头数据不能为空！") | ev=xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L114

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
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminActivityPrizeUserController sig=exportResult(java.lang.Integer,java.lang.Integer,java.lang.String) file=xhy-api/src/main/java/com/shy/admin/controller/AdminActivityPrizeUserController.java#L156-L161 incomingBranch=None
```java
 156:     @GetMapping("exportResult")
 157:     @Operation(summary = "中奖人员导出")
 158:     public Object exportResult(@RequestShId Integer shId, @RequestParam Integer activityId, String prizeLevel) {
 159:         String excel = activityPrizeUserService.exportResult(activityId, prizeLevel, shId);
 160:         return ResponseUtil.ok(excel);
 161:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ActivityPrizeUserServiceImpl sig=exportResult(java.lang.Integer,java.lang.String,java.lang.Integer) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L110-L118 incomingBranch=None
```java
 110:     @Override
 111:     public String exportResult(Integer activityId, String prizeLevel, Integer shId) {
 112:         List<PrizeItemVo> prizeUseList = findPrizeUseList(activityId, prizeLevel, shId);
 113:         if (prizeUseList.isEmpty()) {
 114:             throw new ValidateException("暂无数据可导出！");
 115:         }
 116:         byte[] bytes = ExcelUtils.writeExcel(prizeUseList, "中奖记录", null, PrizeItemVo.class);
 117:         return cosClientUtils.uploadFile(bytes, prizeUseList.get(0).getShId(), CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
 118:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ActivityPrizeUserServiceImpl sig=findPrizeUseList(java.lang.Integer,java.lang.String,java.lang.Integer) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L165-L168 incomingBranch=None
```java
 165:     @Override
 166:     public List<PrizeItemVo> findPrizeUseList(Integer activityId, String prizeLevel, Integer shId) {
 167:         return activityPrizeUserMapper.findPrizeUseList(activityId, prizeLevel, shId);
 168:     }
```

### [4] role=other depth=2 class=com.shy.common.export.excel.ExcelUtils sig=writeExcel(java.util.List,java.lang.String,java.util.List,java.lang.Class,com.alibaba.excel.write.handler.WriteHandler[]) file=xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L96-L98 incomingBranch=None
```java
  96:     public static byte[] writeExcel(List<?> data, String sheetName, List<List<String>> headers, Class<?> clazz, WriteHandler... handlers) {
  97:         return writeExcel(data, sheetName, headers, clazz, true, handlers);
  98:     }
```

### [5] role=component depth=2 class=com.shy.common.util.COSClientUtils sig=uploadFile(byte[],java.lang.Integer,com.shy.common.enums.CosFilePathEnum,com.shy.common.enums.FileSuffixEnum) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1112-L1121 incomingBranch=None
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

### [6] role=other depth=3 class=com.shy.common.export.excel.ExcelUtils sig=writeExcel(java.util.List,java.lang.String,java.util.List,java.lang.Class,boolean,com.alibaba.excel.write.handler.WriteHandler[]) file=xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L100-L102 incomingBranch=None
```java
 100:     public static byte[] writeExcel(List<?> data, String sheetName, List<List<String>> headers, Class<?> clazz, boolean needHead, WriteHandler... handlers) {
 101:         return writeExcel(data, sheetName, headers, clazz, needHead, null, handlers);
 102:     }
```

### [7] role=other depth=3 class=com.shy.common.util.UUIDGen sig=getUUID() file=xhy-common/src/main/java/com/shy/common/util/UUIDGen.java#L16-L18 incomingBranch=None
```java
  16:     public static String getUUID() {
  17:         return UUID.randomUUID().toString().replaceAll("-", "");
  18:     }
```

### [8] role=component depth=3 class=com.shy.common.util.COSClientUtils sig=uploadFile(byte[],java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L273-L296 incomingBranch=None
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

### [9] role=other depth=4 class=com.shy.common.export.excel.ExcelUtils sig=writeExcel(java.util.List,java.lang.String,java.util.List,java.lang.Class,boolean,java.util.List,com.alibaba.excel.write.handler.WriteHandler[]) file=xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L111-L148 incomingBranch=None
```java
 111:     private static byte[] writeExcel(List<?> data, String sheetName, List<List<String>> headers, Class<?> clazz, boolean needHead, List<String> includeFields, WriteHandler... handlers) {
 112:         log.info("========导出excel：" + sheetName);
 113:         if (needHead && headers == null && clazz == null) {
 114:             throw new ValidateException("excel表头数据不能为空！");
 115:         }
 116:         data = truncateExcelRows(data);
 117:         try (ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
 118:             ExcelWriterBuilder builder = EasyExcel.write(bos);
 119:             if (needHead) {
 120:                 if (clazz != null) {
 121:                     builder.head(clazz);
 122:                 } else {
 123:                     builder.head(headers);
 124:                 }
 125:             }
 126:             if (includeFields != null && !includeFields.isEmpty()) {
 127:                 builder.includeColumnFieldNames(includeFields).orderByIncludeColumn(true);
 128:             }
 129: 
 130:             builder.registerWriteHandler(ExcelUtils.cellStyle())
 131:                     .registerWriteHandler(ExcelUtils.customerStyle())
 132:                     .registerWriteHandler(new CustomCellWriteWidthStyleStrategy())
 133:                     .registerWriteHandler(new CustomCellWriteHeightStyleStrategy())
 134:                     .registerWriteHandler(getLongTextCellWriteHandler()); // 处理超长文本
 135: 
 136:             for (WriteHandler handler : handlers) {
 137:                 builder.registerWriteHandler(handler);
 138:             }
 139: 
 140:             sheetName = sheetName.replaceAll("[*/:\\\\\\[\\]?]", "-");
 141:             WriteSheet sheet = EasyExcel.writerSheet(sheetName).needHead(needHead).build();
 142:             builder.build().write(data, sheet).finish();
 143:             return bos.toByteArray();
 144:         } catch (Exception e) {
 145:             log.error(e.getMessage(), e);
 146:         }
 147:         return new byte[0];
 148:     }
```

### [10] role=component depth=4 class=com.shy.common.util.COSClientUtils sig=getCosClient() file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L142-L144 incomingBranch=None
```java
 142:     private COSClient getCosClient() {
 143:         return cosClient;
 144:     }
```

### [11] role=component depth=4 class=com.shy.common.util.COSClientUtils sig=genKey(java.lang.String,int) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L330-L333 incomingBranch=None
```java
 330:     public String genKey(String fileName, int mediaType) {
 331:         String prefix = mediaType == 1 ? config.getCdnAddress() : config.getVideoCdnAddress();
 332:         return prefix + fileName;
 333:     }
```

### [12] role=other depth=5 class=com.shy.common.export.excel.ExcelUtils sig=truncateExcelRows(java.util.List) file=xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L72-L90 incomingBranch=None
```java
  72:     private static List<?> truncateExcelRows(List<?> data) {
  73:         if (data == null || data.isEmpty()) {
  74:             return data;
  75:         }
  76:         List<Object> truncated = new ArrayList<>(data.size());
  77:         for (Object row : data) {
  78:             if (row instanceof List) {
  79:                 List<?> rowList = (List<?>) row;
  80:                 List<Object> newRow = new ArrayList<>(rowList.size());
  81:                 for (Object cell : rowList) {
  82:                     newRow.add(truncateExcelCellValue(cell));
  83:                 }
  84:                 truncated.add(newRow);
  85:             } else {
  86:                 truncated.add(row);
  87:             }
  88:         }
  89:         return truncated;
  90:     }
```

### [13] role=other depth=5 class=com.shy.common.export.excel.ExcelUtils sig=cellStyle() file=xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L194-L212 incomingBranch=None
```java
 194:     public static HorizontalCellStyleStrategy cellStyle() {
 195:         WriteCellStyle headWriteCellStyle = getWriteCellStyle();
 196:         // 内容的策略
 197:         WriteCellStyle contentWriteCellStyle = new WriteCellStyle();
 198:         WriteFont contentWriteFont = new WriteFont();
 199:         // 字体大小
 200:         contentWriteFont.setFontHeightInPoints((short) 12);
 201: 
 202:         contentWriteCellStyle.setWriteFont(contentWriteFont);
 203:         contentWriteCellStyle.setBorderBottom(BorderStyle.THIN);
 204:         contentWriteCellStyle.setBorderLeft(BorderStyle.THIN);
 205:         contentWriteCellStyle.setBorderRight(BorderStyle.THIN);
 206:         contentWriteCellStyle.setBorderTop(BorderStyle.THIN);
 207:         contentWriteCellStyle.setHorizontalAlignment(HorizontalAlignment.CENTER);
 208:         contentWriteCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
 209:         contentWriteCellStyle.setWrapped(true);
 210:         // 这个策略是 头是头的样式 内容是内容的样式 其他的策略可以自己实现
 211:         return new HorizontalCellStyleStrategy(headWriteCellStyle, contentWriteCellStyle);
 212:     }
```

### [14] role=other depth=5 class=com.shy.common.export.excel.ExcelUtils sig=customerStyle() file=xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L238-L260 incomingBranch=None
```java
 238:     public static CellWriteHandler customerStyle() {
 239:         Map<Integer, CellStyle> styleCache = new HashMap<>();
 240:         return new CellWriteHandler() {
 241:             @Override
 242:             public void afterCellCreate(WriteSheetHolder writeSheetHolder, WriteTableHolder writeTableHolder,
 243:                                         Cell cell, Head head, Integer relativeRowIndex, Boolean isHead) {
 244:                 if (!isHead) {
 245:                     Workbook workbook = writeSheetHolder.getSheet().getWorkbook();
 246:                     int styleHashCode = Objects.hash(HorizontalAlignment.CENTER, BorderStyle.THIN, BorderStyle.THIN, BorderStyle.THIN, BorderStyle.THIN);
 247:                     CellStyle cellStyle = styleCache.computeIfAbsent(styleHashCode, k -> {
 248:                         CellStyle newStyle = workbook.createCellStyle();
 249:                         newStyle.setAlignment(HorizontalAlignment.CENTER);
 250:                         newStyle.setBorderBottom(BorderStyle.THIN);
 251:                         newStyle.setBorderLeft(BorderStyle.THIN);
 252:                         newStyle.setBorderRight(BorderStyle.THIN);
 253:                         newStyle.setBorderTop(BorderStyle.THIN);
 254:                         return newStyle;
 255:                     });
 256:                     cell.setCellStyle(cellStyle);
 257:                 }
 258:             }
 259:         };
 260:     }
```

### [15] role=other depth=5 class=com.shy.common.export.excel.ExcelUtils sig=getLongTextCellWriteHandler() file=xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L402-L431 incomingBranch=None
```java
 402:     /**
 403:      * 获取处理超长文本的通用handler，防止单元格内容超过32767字符限制
 404:      * @return
 405:      */
 406:     public static CellWriteHandler getLongTextCellWriteHandler() {
 407:         return new CellWriteHandler() {
 408:             @Override
 409:             public void afterCellDispose(CellWriteHandlerContext context) {
 410:                 Cell cell = context.getCell();
 411:                 // 跳过表头单元格
 412:                 if (cell == null || Boolean.TRUE.equals(context.getHead())) {
 413:                     return;
 414:                 }
 415:                 
 416:                 try {
 417:                     if (cell.getCellType() == CellType.STRING) {
 418:                         String cellValue = cell.getStringCellValue();
 419:                         if (cellValue != null && cellValue.length() > EXCEL_MAX_CELL_LENGTH) {
 420:                             String truncatedText = truncateExcelCellText(cellValue);
 421:                             cell.setCellValue(truncatedText);
 422:                             log.warn("单元格内容过长已截断，原始长度: {} 字符，位置: 行{} 列{}",
 423:                                 cellValue.length(), cell.getRowIndex() + 1, cell.getColumnIndex() + 1);
 424:                         }
 425:                     }
 426:                 } catch (Exception e) {
 427:                     log.error("处理超长文本单元格失败: {}", e.getMessage(), e);
 428:                 }
 429:             }
 430:         };
 431:     }
```

### [16] role=other depth=6 class=com.shy.common.export.excel.ExcelUtils sig=truncateExcelCellValue(java.lang.Object) file=xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L65-L70 incomingBranch=L78 if (row instanceof List)
```java
  65:     private static Object truncateExcelCellValue(Object value) {
  66:         if (value instanceof String) {
  67:             return truncateExcelCellText((String) value);
  68:         }
  69:         return value;
  70:     }
```

### [17] role=other depth=6 class=com.shy.common.export.excel.ExcelUtils sig=getWriteCellStyle() file=xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L214-L228 incomingBranch=None
```java
 214:     private static WriteCellStyle getWriteCellStyle() {
 215:         WriteCellStyle headWriteCellStyle = new WriteCellStyle();
 216:         headWriteCellStyle.setBorderBottom(BorderStyle.THIN);
 217:         headWriteCellStyle.setBorderLeft(BorderStyle.THIN);
 218:         headWriteCellStyle.setBorderRight(BorderStyle.THIN);
 219:         headWriteCellStyle.setBorderTop(BorderStyle.THIN);
 220:         headWriteCellStyle.setHorizontalAlignment(HorizontalAlignment.CENTER);
 221:         WriteFont headWriteFont = new WriteFont();
 222:         // 字体大小
 223:         headWriteFont.setFontHeightInPoints((short) 14);
 224:         headWriteFont.setBold(false);
 225:         headWriteCellStyle.setWriteFont(headWriteFont);
 226:         headWriteCellStyle.setFillBackgroundColor((short) 23);
 227:         return headWriteCellStyle;
 228:     }
```

### [18] role=other depth=6 class=com.shy.common.export.excel.ExcelUtils sig=truncateExcelCellText(java.lang.String) file=xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L50-L63 incomingBranch=L419 if (cellValue != null && cellValue.length() > EXCEL_MAX_CELL_LENGTH)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
