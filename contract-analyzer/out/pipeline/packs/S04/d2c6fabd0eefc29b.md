# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::d2c6fabd0eefc29b`
- routeId: `d2c6fabd0eefc29b`
- service: `xhy-api`
- complexity: `BRANCHED`
- methods: GET
- declaredPath: `/mms/questionnaire/list`
- resolvedPath: `/mms/questionnaire/list`
- controller: `MmsQuestionnaireController`
- handlerSignature: `com.shy.mms.controller.MmsQuestionnaireController#getList(java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Boolean)`
- handlerFile: `xhy-api/src/main/java/com/shy/mms/controller/MmsQuestionnaireController.java`
- handlerSummary: 问卷列表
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
| title | query | java.lang.String | False |  |  |
| page | query | java.lang.Integer | True |  |  |
| limit | query | java.lang.Integer | True |  |  |
| type | query | java.lang.Integer | False | 0 |  |
| isForImport | query | java.lang.Boolean | False | false |  |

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
- tablesRead: xhy_form_field, zp_questionnaire
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_questionnaire | operation=questionnaireMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L150 | via=SelectByExampleMapper.selectByExample
- #2 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L168 if (CollUtil.isNotEmpty(formIds)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2936 | via=SelectByExampleMapper.selectByExample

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

### [1] role=controller depth=0 class=com.shy.mms.controller.MmsQuestionnaireController sig=getList(java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Boolean) file=xhy-api/src/main/java/com/shy/mms/controller/MmsQuestionnaireController.java#L45-L58 incomingBranch=None
```java
  45:     @GetMapping("/list")
  46:     @Operation(summary="问卷列表",parameters = {
  47:             @Parameter(name = "type", description = "问卷类型 0普通问卷 1考试 2投票 3 会员走访 4 信息收集 5 服务窗口 6 投稿"),
  48:             @Parameter(name = "isForImport", description = "是否为选择导入的列表，导入时需要过滤掉有无法导入字段的问卷")
  49:     })
  50:     public Object getList(@RequestParam Integer shId, String title,
  51:                           @RequestParam Integer page, @RequestParam Integer limit,
  52:                           @RequestParam(defaultValue = "0") Integer type, @RequestParam(defaultValue = "false") Boolean isForImport) {
  53:         List<TkQuestionnaire> list = questionnaireService.selectQuestionnaireList(shId, 1, title, new Date(), type, page, limit, true, isForImport);
  54:         HashMap<String, Object> map = new HashMap<>();
  55:         map.put("list", list);
  56:         map.put("total", (int) PageInfo.of(list).getTotal());
  57:         return ResponseUtil.ok(map);
  58:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.QuestionnaireServiceImpl sig=selectQuestionnaireList(int,java.lang.Integer,java.lang.String,java.util.Date,java.lang.Integer,int,int,boolean,boolean) file=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L121-L156 incomingBranch=None
```java
 121:     @Override
 122:     public List<TkQuestionnaire> selectQuestionnaireList(int shId, Integer publishStatus, String title,
 123:                                                          Date publishTime, Integer type, int page, int rows,
 124:                                                          boolean isForWx, boolean isForImport) {
 125:         PageHelper.startPage(page, rows);
 126:         ZPExample example = new ZPExample(TkQuestionnaire.class);
 127:         Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("type", type)
 128:                 .andEqualTo("deleted", 0);
 129:         if (publishStatus != null) {
 130:             criteria.andEqualTo("publishStatus", publishStatus);
 131:         }
 132:         if (title != null) {
 133:             criteria.andLike("title", "%" + title + "%");
 134:         }
 135:         if (publishTime != null) {
 136:             criteria.andLessThanOrEqualTo("publishTime", publishTime);
 137:         }
 138:         if (isForWx && (type == 0 || type == 4 || type == 7)) {
 139:             // 微信小程序 需要过滤 问卷或信息收集过期的记录
 140:             example.and().andIsNull("endTime").orGreaterThanOrEqualTo("endTime", new Date());
 141:         }
 142:         // 给原来的排序增加新的规则
 143:         String orderStr = "publish_status desc, create_time desc";
 144:         if (type == 0 || type == 2 || type == 4 || type == 7) {
 145:             // 如果是问卷 投票 或者信息收集 排序先按发布时间
 146:             orderStr = "publish_time desc, " + orderStr;
 147:         }
 148:         example.setOrderByClause(orderStr);
 149:         //获取结果
 150:         List<TkQuestionnaire> tkQuestionnaires = questionnaireMapper.selectByExample(example);
 151:         //如果是导入的列表，需要过滤掉有无法支持上传的必填字段的问卷
 152:         if (CollUtil.isNotEmpty(tkQuestionnaires) && isForImport) {
 153:             filterImportQuestionnaire(tkQuestionnaires, shId);
 154:         }
 155:         return tkQuestionnaires;
 156:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.QuestionnaireServiceImpl sig=filterImportQuestionnaire(java.util.List,java.lang.Integer) file=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L158-L185 incomingBranch=L152 if (CollUtil.isNotEmpty(tkQuestionnaires) && isForImport)
```java
 158:     /**
 159:      * 过滤掉有无法支持上传的必填字段的问卷
 160:      */
 161:     private void filterImportQuestionnaire(List<TkQuestionnaire> tkQuestionnaires, Integer shId) {
 162:         if (CollUtil.isNotEmpty(tkQuestionnaires)) {
 163:             List<Long> formIds = tkQuestionnaires.stream()
 164:                     .map(TkQuestionnaire::getFormId)
 165:                     .filter(id -> id != null && id != 0)
 166:                     .distinct()
 167:                     .collect(Collectors.toList());
 168:             if (CollUtil.isNotEmpty(formIds)) {
 169:                 List<XhyFormField> allFields = formService.getFieldsByFormIds(shId, formIds, false);
 170:                 Map<Long, List<XhyFormField>> formIdToFields = allFields.stream().collect(Collectors.groupingBy(XhyFormField::getFormId));
 171:                 tkQuestionnaires.removeIf(questionnaire -> {
 172:                     Long formId = questionnaire.getFormId();
 173:                     if (formId == null || formId == 0) {
 174:                         return false;
 175:                     }
 176:                     List<XhyFormField> fields = formIdToFields.get(formId);
 177:                     if (CollUtil.isEmpty(fields)) {
 178:                         return false;
 179:                     }
 180:                     return fields.stream().anyMatch(field ->
 181:                             FormFieldTypeEnum.needHyperlink(field.getParamType()) && Boolean.TRUE.equals(field.getRequired()));
 182:                 });
 183:             }
 184:         }
 185:     }
```

### [4] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getFieldsByFormIds(java.lang.Integer,java.util.List,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2921-L2937 incomingBranch=L168 if (CollUtil.isNotEmpty(formIds))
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
