# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::b7de6fe21cd11b7f`
- routeId: `b7de6fe21cd11b7f`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/${minaCp.name}/wx/examination/list`
- resolvedPath: `/mina/wx/examination/list`
- controller: `WxExaminationController`
- handlerSignature: `com.shy.wx.controller.WxExaminationController#list(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxExaminationController.java`
- handlerSummary: 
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
| shId | query | java.lang.Integer | True |  |  |
| page | query | java.lang.Integer | True |  |  |
| size | query | java.lang.Integer | True |  |  |
| categoryId | query | java.lang.Long | False |  |  |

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
- tablesRead: xhy_sign_up_fee, xhy_sign_up_info, xhy_sign_up_user, zp_activity_wxacode, zp_examination, zp_examination_result
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_examination | operation=examinationMapper.selectExaminationList(shId,title,publishStatus,isWxApp,type,categoryId) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L218 | xmlEvidence=xhy-biz/xhy-biz-training/src/main/resources/com/shy/db/dao/ZpExaminationMapper.xml#L82-121 | dynamicTags=choose/if/otherwise/when
- #2 | kind=read | sqlOp=SELECT | table=zp_activity_wxacode | operation=examinationMapper.selectExaminationList(shId,title,publishStatus,isWxApp,type,categoryId) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L218 | xmlEvidence=xhy-biz/xhy-biz-training/src/main/resources/com/shy/db/dao/ZpExaminationMapper.xml#L82-121 | dynamicTags=choose/if/otherwise/when
- #3 | kind=read | sqlOp=SELECT | table=xhy_sign_up_info | operation=signUpInfoMapper.getFeeBySubjectIds(subjectIds,type) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L409 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpInfoMapper.xml#L85-104 | dynamicTags=foreach
- #4 | kind=read | sqlOp=SELECT | table=xhy_sign_up_fee | operation=signUpInfoMapper.getFeeBySubjectIds(subjectIds,type) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L409 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpInfoMapper.xml#L85-104 | dynamicTags=foreach
- #5 | kind=read | sqlOp=SELECT | table=zp_examination_result | operation=examinationResultMapper.selectByExample(example) | branch=L220 if (!isWxApp) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L250 | via=SelectByExampleMapper.selectByExample
- #6 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=trainingSignUpMapper.getPartakeSubjectIds(shId,type) | branch=L220 if (!isWxApp) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingSignUserServiceImpl.java#L101 | xmlEvidence=xhy-biz/xhy-biz-training/src/main/resources/com/shy/db/dao/TrainingSignUpMapper.xml#L213-220
- #7 | kind=read | sqlOp=SELECT | table=xhy_sign_up_info | operation=trainingSignUpMapper.getPartakeSubjectIds(shId,type) | branch=L220 if (!isWxApp) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingSignUserServiceImpl.java#L101 | xmlEvidence=xhy-biz/xhy-biz-training/src/main/resources/com/shy/db/dao/TrainingSignUpMapper.xml#L213-220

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
- 本接口共 3 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 443, 445

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxExaminationController sig=list(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long) file=xhy-api/src/main/java/com/shy/wx/controller/WxExaminationController.java#L48-L52 incomingBranch=None
```java
  48:     @GetMapping("list")
  49:     public Object list(@RequestParam Integer shId, @RequestParam Integer page, @RequestParam Integer size, Long categoryId) {
  50:         List<ZpExamination> examinations = examinationService.getWxList(shId, page, size, categoryId);
  51:         return ResponseUtil.ok(examinations);
  52:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ExaminationServiceImpl sig=getWxList(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L1145-L1158 incomingBranch=None
```java
1145:     @Override
1146:     public List<ZpExamination> getWxList(Integer shId, Integer page, Integer size, Long categoryId) {
1147:         List<ZpExamination> examinations = getExaminations(shId, null, 1, true, page, size, true, categoryId);
1148:         List<Long> examinationIds = examinations.stream().map(ZpExamination::getId).collect(Collectors.toList());
1149:         Map<Long, XhySignUpFee> feeMap = signUpInfoService.getFeeBySubjectIds(examinationIds, 3);
1150:         examinations.forEach(e -> {
1151:             XhySignUpFee signUpFee = feeMap.get(e.getId());
1152:             if (signUpFee != null) {
1153:                 e.setMemberFee(signUpFee.getMemberFee());
1154:                 e.setNoMemberFee(signUpFee.getNoMemberFee());
1155:             }
1156:         });
1157:         return examinations;
1158:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ExaminationServiceImpl sig=getExaminations(java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Boolean,java.lang.Integer,java.lang.Integer,java.lang.Boolean,java.lang.Long) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L214-L227 incomingBranch=None
```java
 214:     private List<ZpExamination> getExaminations(Integer shId, String title, Integer type, Boolean publishStatus,
 215:                                                 Integer page, Integer size, Boolean isWxApp, Long categoryId) {
 216:         PageHelper.startPage(page, size);
 217: 
 218:         List<ZpExamination> examinations = examinationMapper.selectExaminationList(shId, title, publishStatus, isWxApp, type, categoryId);
 219: 
 220:         if (!isWxApp) {
 221:             Set<Long> resultExam = getResultedExam(shId);
 222:             Set<Long> reportExam = getReportedExam(shId);
 223:             examinations.forEach(e -> e.setExamDelete(resultExam.contains(e.getId()) || reportExam.contains(e.getId())));
 224:         }
 225: 
 226:         return examinations;
 227:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.SignUpInfoServiceImpl sig=getFeeBySubjectIds(java.util.List,int) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L404-L411 incomingBranch=None
```java
 404:     @Override
 405:     public Map<Long, XhySignUpFee> getFeeBySubjectIds(List<Long> subjectIds, int type) {
 406:         if (subjectIds.isEmpty()) {
 407:             return new HashMap<>(0);
 408:         }
 409:         List<XhySignUpFee> feeList = signUpInfoMapper.getFeeBySubjectIds(subjectIds, type);
 410:         return feeList.stream().collect(Collectors.toMap(XhySignUpFee::getSubjectId, e -> e, (a, b) -> a));
 411:     }
```

### [5] role=service depth=3 class=com.shy.db.service.impl.ExaminationServiceImpl sig=getResultedExam(java.lang.Integer) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L239-L252 incomingBranch=L220 if (!isWxApp)
```java
 239:     /**
 240:      * 根据商会id 查询有考试结果的考试id
 241:      *
 242:      * @param shId 商会id
 243:      * @return 有考试结果的考试id List
 244:      */
 245:     private Set<Long> getResultedExam(Integer shId) {
 246:         ZPExample example = new ZPExample(ZpExaminationResult.class);
 247:         example.setDistinct(true);
 248:         example.selectProperties("examinationId");
 249:         example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0);
 250:         return examinationResultMapper.selectByExample(example).stream().map(ZpExaminationResult::getExaminationId)
 251:                 .collect(Collectors.toSet());
 252:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.ExaminationServiceImpl sig=getReportedExam(java.lang.Integer) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L229-L237 incomingBranch=L220 if (!isWxApp)
```java
 229:     /**
 230:      * 根据商会id 查询有人报名的考试id
 231:      *
 232:      * @param shId 商会id
 233:      * @return 有人报名的考试id
 234:      */
 235:     private Set<Long> getReportedExam(Integer shId) {
 236:         return trainingSignUserService.getPartakeSubjectIds(shId, 3);
 237:     }
```

### [7] role=service depth=4 class=com.shy.db.service.impl.TrainingSignUserServiceImpl sig=getPartakeSubjectIds(java.lang.Integer,int) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingSignUserServiceImpl.java#L99-L102 incomingBranch=L220 if (!isWxApp)
```java
  99:     @Override
 100:     public Set<Long> getPartakeSubjectIds(Integer shId, int type) {
 101:         return trainingSignUpMapper.getPartakeSubjectIds(shId, type);
 102:     }
```
