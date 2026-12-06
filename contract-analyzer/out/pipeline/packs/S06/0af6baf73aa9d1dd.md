# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::0af6baf73aa9d1dd`
- routeId: `0af6baf73aa9d1dd`
- service: `xhy-api`
- complexity: `BRANCHED`
- methods: GET
- declaredPath: `/${minaCp.name}/wx/worksCommission/questionnaireDetail`
- resolvedPath: `/mina/wx/worksCommission/questionnaireDetail`
- controller: `WxWorksCommissionController`
- handlerSignature: `com.shy.wx.controller.WxWorksCommissionController#questionnaireDetail(java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxWorksCommissionController.java`
- handlerSummary: 投稿详情
- authLevel: `mina_bearer_or_legacy`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.mina-anonymous] 会员端 /mina/** 匿名准入；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| questionnaireId | query | java.lang.Integer | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（5 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2526`、`xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1924`、`xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1937`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_works_commission, zp_questionnaire
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_questionnaire | operation=questionnaireMapper.selectByPrimaryKey(id) | callSite=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2524 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=xhy_works_commission | operation=worksCommissionMapper.selectCountByExample(example) | branch=L457 if (questionnaire.getCommitLimit() > 0) | callSite=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/WorksCommissionServiceImpl.java#L320 | via=SelectCountByExampleMapper.selectCountByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L2525 if (questionnaire == null || questionnaire.getDeleted() || questionnaire.getPublishStatus() == 0) | snippet=new ValidateException("已下线!") | ev=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2526
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L1923 if (questionnaire == null) | snippet=new ValidateException("该{}不存在",typeName) | ev=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1924
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L1936 if (questionnaire.getDeleted()) | snippet=new ValidateException("该{}不存在",typeName) | ev=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1937
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L1945 if (questionnaire.getEndTime() != null && questionnaire.getEndTime().before(new Date())) | snippet=new ValidateException("该{}已结束",typeName) | ev=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1946
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L1948 if (questionnaire.getPublishStatus() != null && questionnaire.getPublishStatus() == 0) | snippet=new ValidateException("该{}已下线",typeName) | ev=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1949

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
- 0, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxWorksCommissionController sig=questionnaireDetail(java.lang.Integer) file=xhy-api/src/main/java/com/shy/wx/controller/WxWorksCommissionController.java#L43-L48 incomingBranch=None
```java
  43:     @GetMapping("/questionnaireDetail")
  44:     @Operation(summary="投稿详情")
  45:     public Object questionnaireDetail(@RequestParam Integer questionnaireId) {
  46:         TkQuestionnaire questionnaire = worksCommissionService.questionnaireDetail(questionnaireId);
  47:         return ResponseUtil.ok(questionnaire);
  48:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.WorksCommissionServiceImpl sig=questionnaireDetail(java.lang.Integer) file=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/WorksCommissionServiceImpl.java#L454-L462 incomingBranch=None
```java
 454:     @Override
 455:     public TkQuestionnaire questionnaireDetail(Integer questionnaireId) {
 456:         TkQuestionnaire questionnaire = questionnaireService.getById(questionnaireId);
 457:         if (questionnaire.getCommitLimit() > 0) {
 458:             int commitCount = getCommitCount(questionnaireId);
 459:             questionnaire.setCommitCount(commitCount);
 460:         }
 461:         return questionnaire;
 462:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.QuestionnaireServiceImpl sig=getById(java.lang.Integer) file=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2522-L2530 incomingBranch=None
```java
2522:     @Override
2523:     public TkQuestionnaire getById(Integer id) {
2524:         TkQuestionnaire questionnaire = questionnaireMapper.selectByPrimaryKey(id);
2525:         if (questionnaire == null || questionnaire.getDeleted() || questionnaire.getPublishStatus() == 0) {
2526:             throw new ValidateException("已下线!");
2527:         }
2528:         checkQuestionnaire(questionnaire);
2529:         return questionnaire;
2530:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.WorksCommissionServiceImpl sig=getCommitCount(java.lang.Integer) file=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/WorksCommissionServiceImpl.java#L317-L321 incomingBranch=L457 if (questionnaire.getCommitLimit() > 0)
```java
 317:     private int getCommitCount(Integer questionnaireId) {
 318:         ZPExample example = new ZPExample(XhyWorksCommission.class);
 319:         example.and().andEqualTo("questionnaireId",questionnaireId).andEqualTo("deleted", false);
 320:         return worksCommissionMapper.selectCountByExample(example);
 321:     }
```

### [5] role=service depth=3 class=com.shy.db.service.impl.QuestionnaireServiceImpl sig=checkQuestionnaire(com.shy.db.entity.TkQuestionnaire) file=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1921-L1951 incomingBranch=None
```java
1921:     private void checkQuestionnaire(TkQuestionnaire questionnaire) {
1922:         String typeName = "内容";
1923:         if (questionnaire == null) {
1924:             throw new ValidateException("该{}不存在", typeName);
1925:         }
1926:         Integer type = questionnaire.getType();
1927:         if (type == 6) {
1928:             typeName = "投稿";
1929:         } else if (type == 0) {
1930:             typeName = "问卷";
1931:         } else if (type == 4) {
1932:             typeName = "信息收集";
1933:         } else {
1934:             return;
1935:         }
1936:         if (questionnaire.getDeleted()) {
1937:             throw new ValidateException("该{}不存在", typeName);
1938:         }
1939: 
1940:         // 放开作品投稿的结束时间详情校验
1941:         if (type == 6) {
1942:             return;
1943:         }
1944: 
1945:         if (questionnaire.getEndTime() != null && questionnaire.getEndTime().before(new Date())) {
1946:             throw new ValidateException("该{}已结束", typeName);
1947:         }
1948:         if (questionnaire.getPublishStatus() != null && questionnaire.getPublishStatus() == 0) {
1949:             throw new ValidateException("该{}已下线", typeName);
1950:         }
1951:     }
```
