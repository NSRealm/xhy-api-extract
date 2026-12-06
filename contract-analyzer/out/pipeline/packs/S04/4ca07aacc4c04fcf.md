# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::4ca07aacc4c04fcf`
- routeId: `4ca07aacc4c04fcf`
- service: `xhy-api`
- complexity: `BRANCHED`
- methods: GET
- declaredPath: `/mms/form/subFormAnswers`
- resolvedPath: `/mms/form/subFormAnswers`
- controller: `MmsFormController`
- handlerSignature: `com.shy.mms.controller.MmsFormController#getSubFormAnswers(java.lang.Integer,java.util.List,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/mms/controller/MmsFormController.java`
- handlerSummary: 获取子表单答案
- authLevel: `public_ignore_path`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
- keyCrosscutting:
  - [auth.ignore-path] 安全链白名单（完全跳过认证与主体校验）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | query | java.lang.Integer | True |  |  |
| formIds | query | java.util.List<java.lang.Long> | True |  |  |
| recordId | query | java.lang.Long | False |  |  |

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
- tablesRead: xhy_form_answer, xhy_form_field
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | branch=L6670 else !(recordId == null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6704 | via=SelectByExampleMapper.selectByExample
- #2 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2936 | via=SelectByExampleMapper.selectByExample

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
- 本接口共 1 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 443, 445

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.mms.controller.MmsFormController sig=getSubFormAnswers(java.lang.Integer,java.util.List,java.lang.Long) file=xhy-api/src/main/java/com/shy/mms/controller/MmsFormController.java#L88-L93 incomingBranch=None
```java
  88:     @Operation(summary = "获取子表单答案")
  89:     @GetMapping("/subFormAnswers")
  90:     public Object getSubFormAnswers(@RequestParam Integer shId, @RequestParam List<Long> formIds, Long recordId) {
  91:         List<FormPageBo> pages = formService.getSubFormAnswers(shId, formIds, recordId, true);
  92:         return ResponseUtil.ok(pages);
  93:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.FormServiceImpl sig=getSubFormAnswers(java.lang.Integer,java.util.List,java.lang.Long,boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6664-L6693 incomingBranch=None
```java
6664:     @Override
6665:     public List<FormPageBo> getSubFormAnswers(Integer shId, List<Long> formIds, Long recordId, boolean onlyShow) {
6666:         if (formIds.isEmpty()) {
6667:             return Collections.emptyList();
6668:         }
6669:         List<XhyFormAnswer> answers;
6670:         if (recordId == null) {
6671:             answers = Collections.emptyList();
6672:         } else {
6673:             answers = getAnswerByFormIds(shId, formIds, recordId);
6674:         }
6675:         List<XhyFormField> fieldList = getFieldsByFormIds(shId, formIds, onlyShow);
6676:         Map<Long, List<XhyFormField>> fieldMap = fieldList.stream().collect(Collectors.groupingBy(XhyFormField::getFormId));
6677:         answers.forEach(e -> e.trans2Answers(fieldMap.getOrDefault(e.getFormId(), new ArrayList<>())));
6678:         Map<Long, List<XhyFormAnswer>> ansMap = answers.stream().collect(Collectors.groupingBy(XhyFormAnswer::getFormId));
6679: 
6680:         return formIds.stream().map(e -> {
6681:             List<XhyFormAnswer> list = ansMap.get(e);
6682:             FormPageBo bo = new FormPageBo();
6683:             bo.setFormId(e);
6684:             if (list == null) {
6685:                 List<XhyFormField> formFields = fieldMap.getOrDefault(e, Collections.emptyList());
6686:                 List<FormPageBo> formPageBos = FormAnswerUtils.transField2Page(e, formFields.stream().map(XhyFormField::trans2Bo).collect(Collectors.toList()));
6687:                 return formPageBos.isEmpty() ? null : formPageBos.get(0);
6688:             }
6689:             List<PageFieldBo> fieldBos = list.stream().map(XhyFormAnswer::toPageFieldAnswerBo).collect(Collectors.toList());
6690:             bo.setPageFieldAnswers(fieldBos);
6691:             return bo;
6692:         }).filter(Objects::nonNull).collect(Collectors.toList());
6693:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=getAnswerByFormIds(java.lang.Integer,java.util.List,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6695-L6705 incomingBranch=L6670 else !(recordId == null)
```java
6695:     private List<XhyFormAnswer> getAnswerByFormIds(Integer shId, List<Long> formIds, Long recordId) {
6696:         if (formIds.isEmpty()) {
6697:             return Collections.emptyList();
6698:         }
6699:         ZPExample example = new ZPExample(XhyFormAnswer.class);
6700:         example.or().andEqualTo("shId", shId).andEqualTo("recordId", recordId)
6701:                 .andIn("formId", formIds).andEqualTo("deleted", 0);
6702:         //子表单题内的多个条目同样按序号展示，历史数据存在序号为空、为0或重复的行，用行标识兜底
6703:         example.setOrderByClause("idx asc, id asc");
6704:         return answerMapper.selectByExample(example);
6705:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=getFieldsByFormIds(java.lang.Integer,java.util.List,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2921-L2937 incomingBranch=None
```java
2921:     @Override
2922:     public List<XhyFormField> getFieldsByFormIds(Integer shId, List<Long> formIds, Boolean onlyShow) {
2923:         if (CollUtil.isEmpty(formIds)) {
2924:             return Collections.emptyList();
2925:         }
2926:         ZPExample example = new ZPExample(XhyFormField.class);
2927:         Example.Criteria criteria = example.createCriteria().andEqualTo("deleted", 0)
2928:                 .andIn("formId", formIds);
2929:         if (onlyShow!= null && onlyShow) {
2930:             criteria.andEqualTo("onShow", 1);
2931:         }
2932:         if (shId != null) {
2933:             criteria.andEqualTo("shId", shId);
2934:         }
2935:         example.setOrderByClause("page_id,sort_order");
2936:         return fieldMapper.selectByExample(example);
2937:     }
```

### [5] role=other depth=2 class=com.shy.common.util.FormAnswerUtils sig=transField2Page(java.lang.Long,java.util.List) file=xhy-common/src/main/java/com/shy/common/util/FormAnswerUtils.java#L90-L98 incomingBranch=L6684 if (list == null)
```java
  90:     public static  List<FormPageBo> transField2Page(Long formId, List<FormFieldBo> fieldAnswers) {
  91:         if (fieldAnswers == null) {
  92:             return Collections.emptyList();
  93:         }
  94:         return fieldAnswers.stream()
  95:                 .collect(Collectors.groupingBy(FormFieldBo::getPageId))
  96:                 .entrySet().stream().map(e -> buildPage(e, formId))
  97:                 .map(FormAnswerUtils::buildIdx).collect(Collectors.toList());
  98:     }
```

### [6] role=other depth=3 class=com.shy.common.util.FormAnswerUtils sig=buildPage(java.util.Map.Entry,java.lang.Long) file=xhy-common/src/main/java/com/shy/common/util/FormAnswerUtils.java#L116-L122 incomingBranch=L6684 if (list == null)
```java
 116:     private static PageFieldBo buildPage(Map.Entry<Long, List<FormFieldBo>> pageFieldAnswer, Long formId) {
 117:         PageFieldBo answer = new PageFieldBo();
 118:         answer.setFields(pageFieldAnswer.getValue());
 119:         answer.setPageId(pageFieldAnswer.getKey());
 120:         answer.setFormId(formId);
 121:         return answer;
 122:     }
```
