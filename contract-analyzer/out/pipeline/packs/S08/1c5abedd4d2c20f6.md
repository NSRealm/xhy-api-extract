# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::1c5abedd4d2c20f6`
- routeId: `1c5abedd4d2c20f6`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/admin/import_exl/getMemberImportExcel`
- resolvedPath: `/admin/import_exl/getMemberImportExcel`
- controller: `AdminImportController`
- handlerSignature: `com.shy.admin.controller.AdminImportController#getMemberImportExcel(java.lang.Integer,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminImportController.java`
- handlerSummary: 获取导入会员的excel模板
- handlerDoc: @param shId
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
| memberType | query | java.lang.Integer | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（1 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L114`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L114`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_form_field, xhy_form_page, xhy_global_form_config
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_form_page | operation=pageMapper.selectByExample(example) | branch=L2870 if (memberType == null || memberType == 0) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L995 | via=SelectByExampleMapper.selectByExample
- #2 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #3 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L2870 if (memberType == null || memberType == 0) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L113 if (needHead && headers == null && clazz == null) | snippet=new ValidateException("excel表头数据不能为空！") | ev=xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L114

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49
- ev#2 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#3 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#4 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=26 | reason=LLM 源码切片仅保留前 24/26 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- （tablesWritten 为空，无需 db_write 条目）

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 2 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminImportController sig=getMemberImportExcel(java.lang.Integer,java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminImportController.java#L38-L46 incomingBranch=None
```java
  38:     /**
  39:      * @param shId
  40:      */
  41:     @GetMapping("getMemberImportExcel")
  42:     @Operation(summary = "获取导入会员的excel模板")
  43:     public Object getMemberImportExcel(@RequestShId Integer shId, @RequestParam Integer memberType) {
  44:         String excel = memberDataImportService.getMemberImportExcel(shId, memberType);
  45:         return ResponseUtil.ok(excel);
  46:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.MemberDataImportServiceImpl sig=getMemberImportExcel(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L827-L894 incomingBranch=None
```java
 827:     @Override
 828:     public String getMemberImportExcel(Integer shId, Integer memberType) {
 829:         List<PageFieldBo> memberPageFields = formService.getMemberPageFields(shId, memberType);
 830: 
 831:         if (memberType == 2) {
 832:             for (PageFieldBo pageField : memberPageFields) {
 833:                 if (Objects.equals(pageField.getFlag(), SubjectEnum.DELEGATE_FIELD_FORM.getSubjectType())) {
 834:                     pageField.getFields().removeIf(e -> StaticFieldPool.COMPANY_NAME.getFieldProperty().equals(e.getFieldProperty()));
 835:                 }
 836:             }
 837:         }
 838:         List<FormFieldBo> memberFields = memberPageFields.stream().flatMap(e -> e.getFields().stream()).collect(Collectors.toList());
 839: 
 840:         String note;
 841:         if (memberType == 4) {
 842:             //任职导入必须填写分支机构
 843:             memberFields.stream().filter(e -> e.getFieldProperty().equals(BRANCH_ID.getFieldProperty()))
 844:                     .findAny().ifPresent(e -> e.setRequired(true));
 845:             note = "注意：标红为必填项，单元格如果有多条数据统一使用/分割。";
 846:         } else {
 847:             memberFields.removeIf(e -> BRANCH_ID.getFieldProperty().equals(e.getFieldProperty()));
 848:             note = "注意：标红为必填项，单元格如果有多条数据统一使用/分割。联系人可以填写多个，但信息一定要从上到下一一对应";
 849:         }
 850:         List<List<String>> heads =  memberFields.stream().sorted(Comparator.comparing(FormFieldBo::getPageId).thenComparing(FormFieldBo::getSortOrder))
 851:                 .map(e -> {
 852:                     List<String> head = new ArrayList<>();
 853:                     head.add(note);
 854:                     head.add(e.getFieldName());
 855:                     return head;
 856:                 }).collect(Collectors.toList());
 857:         List<String> required = memberFields.stream().filter(FormFieldBo::getRequired).map(FormFieldBo::getFieldName).collect(Collectors.toList());
 858:         //heads.add(Stream.of(note, "管理员").collect(Collectors.toList()));
 859:         //heads.add(Stream.of(note, "会员标签").collect(Collectors.toList()));
 860:         if (memberType == 1) {
 861:             heads.add(Stream.of(note, "拟任职机构").collect(Collectors.toList()));
 862:             heads.add(Stream.of(note, "拟任职职务").collect(Collectors.toList()));
 863:         }
 864: 
 865:         byte[] bytes = ExcelUtils
 866:                 .writeExcel(new ArrayList<>(0), "导入模板", heads, null,
 867:                         new CellWriteHandler() {
 868:                             @Override
 869:                             public void afterCellDispose(CellWriteHandlerContext context) {
 870:                                 // 当前事件会在 数据设置到poi的cell里面才会回调
 871:                                 // 判断不是头的情况 如果是fill 的情况 这里会==null 所以用true
 872:                                 if (BooleanUtils.isTrue(context.getHead())) {
 873:                                     // 第一个单元格
 874:                                     // 只要不是头 一定会有数据 当然fill 的情况可能要context.getCellDataList() ,这个需要看模板，因为一个单元格会有多个 WriteCellData
 875:                                     WriteCellData<?> cellData = context.getFirstCellData();
 876:                                     // 这里需要去cellData 获取样式
 877:                                     // 很重要的一个原因是 WriteCellStyle 和 dataFormatData绑定的 简单的说 比如你加了 DateTimeFormat
 878:                                     // ，已经将writeCellStyle里面的dataFormatData 改了 如果你自己new了一个WriteCellStyle，可能注解的样式就失效了
 879:                                     // 然后 getOrCreateStyle 用于返回一个样式，如果为空，则创建一个后返回
 880:                                     if (required.contains(cellData.getStringValue())) {
 881:                                         WriteCellStyle writeCellStyle = cellData.getOrCreateStyle();
 882:                                         WriteFont font = new WriteFont();
 883:                                         font.setFontHeightInPoints((short) 14);
 884:                                         font.setColor(IndexedColors.RED1.getIndex());
 885:                                         writeCellStyle.setWriteFont(font);
 886:                                         // 这里需要指定 FillPatternType 为FillPatternType.SOLID_FOREGROUND
 887:                                         writeCellStyle.setFillPatternType(FillPatternType.SOLID_FOREGROUND);
 888:                                     }
 889:                                     // 这样样式就设置好了 后面有个FillStyleCellWriteHandler 默认会将 WriteCellStyle 设置到 cell里面去 所以可以不用管了
 890:                                 }
 891:                             }
 892:                         });
 893:         return cosClientUtils.uploadFile(bytes, shId, "导入模板", CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
 894:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=getMemberPageFields(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2861-L2900 incomingBranch=None
```java
2861:     /**
2862:      * 获取会员的表单字段信息
2863:      * @param shId shId
2864:      * @param memberType 0仅会员字段 1 个人会员字段 2 单位会员字段
2865:      * @return 会员的表单字段信息
2866:      */
2867:     @Override
2868:     public List<PageFieldBo> getMemberPageFields(Integer shId, Integer memberType) {
2869:         XhyGlobalFormConfig formConfig = getGlobalFormConfig(shId);
2870:         if (memberType == null || memberType == 0) {
2871:             List<XhyFormField> poolFields = getFields(shId, formConfig.getMemberPool(), false);
2872:             List<XhyFormField> companyMemberFields = getFields(shId, formConfig.getCompanyMemberForm(), false);
2873:             List<XhyFormField> personalMemberFields = getFields(shId, formConfig.getPersonalMemberForm(), false);
2874:             companyMemberFields.addAll(personalMemberFields);
2875:             List<String> fieldKeys = companyMemberFields.stream().map(XhyFormField::getAnswerMapKey).distinct().collect(Collectors.toList());
2876:             poolFields.removeIf(e -> !fieldKeys.contains(e.getAnswerMapKey()));
2877:             List<XhyFormPage> pageList = getPageList(shId, formConfig.getCompanyMemberForm());
2878:             return pageList.stream().filter(e -> Objects.equals(e.getFlag(), SubjectEnum.MEMBER_FIELD_FORM.getSubjectType()))
2879:                     .map(e -> {
2880:                         List<FormFieldBo> fieldBos = poolFields
2881:                                 .stream().peek(f -> f.setPageId(e.getId()))
2882:                                 .map(XhyFormField::trans2Bo).collect(Collectors.toList());
2883:                         PageFieldBo pageFieldBo = new PageFieldBo();
2884:                         BeanUtils.copyProperties(e, pageFieldBo);
2885:                         pageFieldBo.setPageId(e.getId());
2886:                         pageFieldBo.setFields(fieldBos);
2887:                         return pageFieldBo;
2888:                     }).collect(Collectors.toList());
2889:         }
2890:         Long formId;
2891:         if (memberType == 1) {
2892:             formId = formConfig.getPersonalMemberForm();
2893:         } else if (memberType == 2) {
2894:             formId = formConfig.getCompanyMemberForm();
2895:         } else {
2896:             formId = formConfig.getOfferForm();
2897:         }
2898: 
2899:         return getPageWithFields(shId, formId);
2900:     }
```

### [4] role=other depth=2 class=com.shy.common.export.excel.ExcelUtils sig=writeExcel(java.util.List,java.lang.String,java.util.List,java.lang.Class,com.alibaba.excel.write.handler.WriteHandler[]) file=xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L96-L98 incomingBranch=None
```java
  96:     public static byte[] writeExcel(List<?> data, String sheetName, List<List<String>> headers, Class<?> clazz, WriteHandler... handlers) {
  97:         return writeExcel(data, sheetName, headers, clazz, true, handlers);
  98:     }
```

### [5] role=component depth=2 class=com.shy.common.util.COSClientUtils sig=uploadFile(byte[],java.lang.Integer,java.lang.String,com.shy.common.enums.CosFilePathEnum,com.shy.common.enums.FileSuffixEnum) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1145-L1156 incomingBranch=None
```java
1145:     /**
1146:      * 上传带标题的文件
1147:      * @param bytes 字节数组
1148:      * @param title 文件标题
1149:      * @param filePath 文件夹路径
1150:      * @param suffix 文件后缀
1151:      * @return cos地址
1152:      */
1153:     public String uploadFile(byte[] bytes, Integer shId, String title, CosFilePathEnum filePath, FileSuffixEnum suffix) {
1154:         String fullName = "shy/" + shId + filePath.getPath() + title + "-" + System.currentTimeMillis() + "." + suffix.getSuffix();
1155:         return uploadFile(bytes, fullName);
1156:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584 incomingBranch=None
```java
1580:     @Override
1581:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
1582:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
1583:         return formQueryService.getGlobalFormConfig(shId);
1584:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230 incomingBranch=L2870 if (memberType == null || memberType == 0)
```java
 226:     @Override
 227:     public List<XhyFormField> getFields(Integer shId, Long formId, Boolean onlyShow) {
 228:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
 229:         return formQueryService.getFields(shId, formId, onlyShow);
 230:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getPageList(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L989-L996 incomingBranch=L2870 if (memberType == null || memberType == 0)
```java
 989:     @Override
 990:     public List<XhyFormPage> getPageList(Integer shId, Long formId) {
 991:         ZPExample example = new ZPExample(XhyFormPage.class);
 992:         example.and().andEqualTo("shId", shId).andEqualTo("formId", formId)
 993:                 .andEqualTo("deleted", 0);
 994:         example.setOrderByClause("sort_order");
 995:         return pageMapper.selectByExample(example);
 996:     }
```

### [9] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getPageWithFields(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2902-L2919 incomingBranch=None
```java
2902:     @Override
2903:     public List<PageFieldBo> getPageWithFields(Integer shId, Long formId) {
2904:         List<XhyFormPage> pageList = getPageList(shId, formId);
2905:         List<XhyFormField> fields = getFields(shId, formId, false);
2906:         Map<Long, List<XhyFormField>> pageFieldMap = fields.stream().collect(Collectors.groupingBy(XhyFormField::getPageId));
2907:         return pageList.stream()
2908:                 .map(e -> {
2909:                     List<FormFieldBo> fieldBos = pageFieldMap.getOrDefault(e.getId(), new ArrayList<>(0))
2910:                             .stream().map(XhyFormField::trans2Bo)
2911:                             .peek(f -> f.setFlag(e.getFlag()))
2912:                             .collect(Collectors.toList());
2913:                     PageFieldBo pageFieldBo = new PageFieldBo();
2914:                     BeanUtils.copyProperties(e, pageFieldBo);
2915:                     pageFieldBo.setPageId(e.getId());
2916:                     pageFieldBo.setFields(fieldBos);
2917:                     return pageFieldBo;
2918:                 }).collect(Collectors.toList());
2919:     }
```

### [10] role=other depth=3 class=com.shy.common.export.excel.ExcelUtils sig=writeExcel(java.util.List,java.lang.String,java.util.List,java.lang.Class,boolean,com.alibaba.excel.write.handler.WriteHandler[]) file=xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L100-L102 incomingBranch=None
```java
 100:     public static byte[] writeExcel(List<?> data, String sheetName, List<List<String>> headers, Class<?> clazz, boolean needHead, WriteHandler... handlers) {
 101:         return writeExcel(data, sheetName, headers, clazz, needHead, null, handlers);
 102:     }
```

### [11] role=component depth=3 class=com.shy.common.util.COSClientUtils sig=uploadFile(byte[],java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L273-L296 incomingBranch=None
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

### [12] role=service depth=4 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39 incomingBranch=None
```java
  35:     @Override
  36:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
  37:         // 与 FormServiceImpl#getGlobalFormConfig 逐字一致
  38:         return formConfigMapper.selectByPrimaryKey(shId);
  39:     }
```

### [13] role=service depth=4 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L75-L79 incomingBranch=L2870 if (memberType == null || memberType == 0)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [14] role=other depth=4 class=com.shy.common.export.excel.ExcelUtils sig=writeExcel(java.util.List,java.lang.String,java.util.List,java.lang.Class,boolean,java.util.List,com.alibaba.excel.write.handler.WriteHandler[]) file=xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L111-L148 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [15] role=component depth=4 class=com.shy.common.util.COSClientUtils sig=getCosClient() file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L142-L144 incomingBranch=None
```java
 142:     private COSClient getCosClient() {
 143:         return cosClient;
 144:     }
```

### [16] role=component depth=4 class=com.shy.common.util.COSClientUtils sig=genKey(java.lang.String,int) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L330-L333 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [17] role=service depth=5 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L81-L98 incomingBranch=L2870 if (memberType == null || memberType == 0)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=other depth=5 class=com.shy.common.export.excel.ExcelUtils sig=truncateExcelRows(java.util.List) file=xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L72-L90 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=other depth=5 class=com.shy.common.export.excel.ExcelUtils sig=cellStyle() file=xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L194-L212 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=other depth=5 class=com.shy.common.export.excel.ExcelUtils sig=customerStyle() file=xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L238-L260 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=other depth=5 class=com.shy.common.export.excel.ExcelUtils sig=getLongTextCellWriteHandler() file=xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L402-L431 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=component depth=6 class=com.shy.db.service.support.FormFieldReadSupport sig=fillOptionCounter(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L41-L56 incomingBranch=L2870 if (memberType == null || memberType == 0)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=other depth=6 class=com.shy.common.export.excel.ExcelUtils sig=truncateExcelCellValue(java.lang.Object) file=xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L65-L70 incomingBranch=L78 if (row instanceof List)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=other depth=6 class=com.shy.common.export.excel.ExcelUtils sig=getWriteCellStyle() file=xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L214-L228 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
