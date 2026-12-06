# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::7b69df90fc5bdc5b`
- routeId: `7b69df90fc5bdc5b`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/pcWeb/home/courseDetail`
- resolvedPath: `/pcWeb/home/courseDetail`
- controller: `PcHomeController`
- handlerSignature: `com.shy.pcWeb.controller.PcHomeController#courseDetail(java.lang.Integer,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/pcWeb/controller/PcHomeController.java`
- handlerSummary: 
- handlerDoc: 官网获取在线培训信息 @param courseId  课程id
- authLevel: `public_ignore_path`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
- keyCrosscutting:
  - [auth.ignore-path] 安全链白名单（完全跳过认证与主体校验）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
  - [ratelimit.global-ip-uri] 全局 IP+URI 频控与官网关闭开关过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L45-L48`、`xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L33-L179`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L66`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L181`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.domain-mapping-api] 官网域名映射租户/站点注入（xhy-api @DomainMapping）；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/DomainMappingResolverRegistrar.java#L65-L67`、`xhy-api/src/main/java/com/shy/pcWeb/config/DomainMappingResolverRegistrar.java#L34-L70`、`xhy-api/src/main/java/com/shy/pcWeb/config/ShIdDomainMappingResolver.java#L29-L145`、`xhy-api/src/main/java/com/shy/pcWeb/config/anno/DomainMapping.java#L14-L17`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shIdMapping | context | java.lang.Integer | False |  | pcWeb.domainShId |
| courseId | query | java.lang.Long | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 456 | json | application/json |  |
| 2 | return | 200 | 0 | json | application/json |  |
| 3 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 4 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 6 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（2 处） |
证据：
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L45`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L61`
  - responses[6].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L45`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L61`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_sign_up_fee, xhy_sign_up_info, zp_activity_wxacode, zp_cert, zp_cert_page, zp_cert_page_content, zp_online_classroom, zp_training_course
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_training_course | operation=courseMapper.selectByPrimaryKey(courseId) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L1072 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=zp_activity_wxacode | operation=codeMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/ActivityWxacodeServiceImpl.java#L63 | via=dao-method-heuristic
- #3 | kind=read | sqlOp=SELECT | table=xhy_sign_up_info | operation=signUpInfoMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L147 | via=SelectByExampleMapper.selectByExample
- #4 | kind=read | sqlOp=SELECT | table=zp_online_classroom | operation=onlineClassroomMapper.getTotalHoursByCourseId(shId,contentCourseId) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L338 | xmlEvidence=xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/ZpOnlineClassroomMapper.xml#L27-30
- #5 | kind=read | sqlOp=SELECT | table=xhy_sign_up_info | operation=signUpInfoMapper.getFeeBySubjectIds(subjectIds,type) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L409 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpInfoMapper.xml#L85-104 | dynamicTags=foreach
- #6 | kind=read | sqlOp=SELECT | table=xhy_sign_up_fee | operation=signUpInfoMapper.getFeeBySubjectIds(subjectIds,type) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L409 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpInfoMapper.xml#L85-104 | dynamicTags=foreach
- #7 | kind=read | sqlOp=SELECT | table=zp_cert | operation=certMapper.selectByPrimaryKey(certId) | branch=L1088 if (signUpInfo.getCertId() != null && signUpInfo.getCertId() > 0) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L249 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #8 | kind=read | sqlOp=SELECT | table=zp_training_course | operation=courseMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L122 | via=dao-method-heuristic
- #9 | kind=read | sqlOp=SELECT | table=zp_cert_page | operation=certPageMapper.selectByExample(example) | branch=L259 if (cert != null && Boolean.TRUE.equals(needContent)) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L335 | via=SelectByExampleMapper.selectByExample
- #10 | kind=read | sqlOp=SELECT | table=zp_cert_page_content | operation=certPageContentMapper.selectByExample(example) | branch=L336 if (withContent && pages != null && !pages.isEmpty()) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L354 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(course == null,"未找到课程！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L45
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(source.getContentSourceId() != null && source.getContentSourceId() > 0,"被引用的课程不能再引用其他课程") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L61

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
- 0, 426, 443, 445, 447, 456

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.pcWeb.controller.PcHomeController sig=courseDetail(java.lang.Integer,java.lang.Long) file=xhy-api/src/main/java/com/shy/pcWeb/controller/PcHomeController.java#L118-L130 incomingBranch=None
```java
 118:     /**
 119:      * 官网获取在线培训信息
 120:      *
 121:      * @param courseId 课程id
 122:      */
 123:     @GetMapping("courseDetail")
 124:     public Object courseDetail(@DomainMapping Integer shIdMapping, @RequestParam Long courseId) {
 125:         ZpTrainingCourse course = trainingService.getPcCourseDetail(shIdMapping, courseId);
 126:         if (course == null) {
 127:             return ResponseUtil.fail(456, "未找到培训信息！");
 128:         }
 129:         return ResponseUtil.ok(course);
 130:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.TrainingServiceImpl sig=getPcCourseDetail(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L1067-L1099 incomingBranch=None
```java
1067:     /**
1068:      * 官网培训详情：只读已有报名码/查看码，不补生成。
1069:      */
1070:     @Override
1071:     public ZpTrainingCourse getPcCourseDetail(Integer shId, Long courseId) {
1072:         ZpTrainingCourse course = courseMapper.selectByPrimaryKey(courseId);
1073:         if (course == null || Boolean.TRUE.equals(course.getDeleted())) {
1074:             return null;
1075:         }
1076:         if (!Objects.equals(course.getShId(), shId)) {
1077:             return new ZpTrainingCourse();
1078:         }
1079:         TkActivityWxacode wxCode = wxacodeService.selectByTypeAndSubjectId(shId, WxCodeTypeEnum.WX_CODE_COURSE.getKey(), courseId);
1080:         if (wxCode != null) {
1081:             course.setSignUpCode(wxCode.getRegisterCode());
1082:         }
1083:         List<XhySignUpInfo> signUpInfos = signUpInfoService.getListBySubjectIds(Collections.singletonList(courseId), 2);
1084:         if (CollUtil.isNotEmpty(signUpInfos)) {
1085:             XhySignUpInfo signUpInfo = signUpInfos.get(0);
1086:             course.setFeeDesc(signUpInfo.getFeeDesc());
1087:             course.setFeeRemark(signUpInfo.getFeeRemark());
1088:             if (signUpInfo.getCertId() != null && signUpInfo.getCertId() > 0) {
1089:                 ZpCert cert = certService.getCertById(signUpInfo.getCertId());
1090:                 if (cert != null) {
1091:                     course.setCertName(cert.getCertName());
1092:                 }
1093:             }
1094:         }
1095:         // 详情也补价格
1096:         fillCourseFees(Collections.singletonList(course));
1097:         course.setTotalHours(onlineClassroomService.getTotalHoursByCourseId(course.getShId(), courseId));
1098:         return course;
1099:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ActivityWxacodeServiceImpl sig=selectByTypeAndSubjectId(java.lang.Integer,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/ActivityWxacodeServiceImpl.java#L56-L64 incomingBranch=None
```java
  56:     @Override
  57:     public TkActivityWxacode selectByTypeAndSubjectId(Integer shId, Integer type, Long subjectId) {
  58:         ZPExample example = new ZPExample(TkActivityWxacode.class);
  59:         example.or().andEqualTo("shId", shId)
  60:                 .andEqualTo("type", type)
  61:                 .andEqualTo("subjectId", subjectId)
  62:                 .andEqualTo("deleted", 0);
  63:         return codeMapper.selectByExampleLimitOne(example);
  64:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.SignUpInfoServiceImpl sig=getListBySubjectIds(java.util.List,int) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L139-L148 incomingBranch=None
```java
 139:     @Override
 140:     public List<XhySignUpInfo> getListBySubjectIds(List<?> subjectIds, int type) {
 141:         if (subjectIds.isEmpty()) {
 142:             return new ArrayList<>(0);
 143:         }
 144:         ZPExample example = new ZPExample(XhySignUpInfo.class);
 145:         example.or().andIn("subjectId", subjectIds).andEqualTo("type", type)
 146:                 .andEqualTo("deleted", 0);
 147:         return signUpInfoMapper.selectByExample(example);
 148:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.CertServiceImpl sig=getCertById(java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L463-L466 incomingBranch=L1088 if (signUpInfo.getCertId() != null && signUpInfo.getCertId() > 0)
```java
 463:     @Override
 464:     public ZpCert getCertById(Integer certId) {
 465:         return certTemplateService.getCertById(certId);
 466:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.TrainingServiceImpl sig=fillCourseFees(java.util.List) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L979-L996 incomingBranch=None
```java
 979:     @Override
 980:     public void fillCourseFees(List<ZpTrainingCourse> courses) {
 981:         if (CollUtil.isEmpty(courses)) {
 982:             return;
 983:         }
 984:         List<Long> ids = courses.stream().map(ZpTrainingCourse::getId).filter(Objects::nonNull).collect(Collectors.toList());
 985:         if (ids.isEmpty()) {
 986:             return;
 987:         }
 988:         Map<Long, XhySignUpFee> feeMap = signUpInfoService.getFeeBySubjectIds(ids, 2);
 989:         courses.forEach(course -> {
 990:             XhySignUpFee fee = feeMap.get(course.getId());
 991:             if (fee != null) {
 992:                 course.setFee(fee.getMemberFee());
 993:                 course.setNoMemberFee(fee.getNoMemberFee());
 994:             }
 995:         });
 996:     }
```

### [7] role=service depth=2 class=com.shy.db.service.impl.OnlineClassroomServiceImpl sig=getTotalHoursByCourseId(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L333-L339 incomingBranch=None
```java
 333:     @Override
 334:     public Float getTotalHoursByCourseId(Integer shId, Long courseId) {
 335:         // 引用课程的总学时取内容源课程；入参仍是原课程 id
 336:         Long contentCourseId = courseId == null || courseId <= 0
 337:                 ? courseId : courseContentSourceSpi.resolveContentCourseId(shId, courseId);
 338:         return onlineClassroomMapper.getTotalHoursByCourseId(shId, contentCourseId);
 339:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.CertTemplateServiceImpl sig=getCertById(java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L242-L245 incomingBranch=L1088 if (signUpInfo.getCertId() != null && signUpInfo.getCertId() > 0)
```java
 242:     @Override
 243:     public ZpCert getCertById(Integer certId) {
 244:         return getCertById(certId, false);
 245:     }
```

### [9] role=service depth=3 class=com.shy.db.service.impl.SignUpInfoServiceImpl sig=getFeeBySubjectIds(java.util.List,int) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L404-L411 incomingBranch=None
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

### [10] role=service depth=3 class=com.shy.db.training.spi.CourseContentSourceSpiImpl sig=resolveContentCourseId(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/training/spi/CourseContentSourceSpiImpl.java#L19-L30 incomingBranch=None
```java
  19:     @Override
  20:     public Long resolveContentCourseId(Integer shId, Long courseId) {
  21:         if (courseId == null || courseId <= 0) {
  22:             return courseId;
  23:         }
  24:         // 读链路容错：课程不存在（已删/脏 id）时按原 id 返回，保持原查询结果为空而不是抛异常
  25:         ZpTrainingCourse course = courseContentResolver.getCourse(shId, courseId);
  26:         if (course == null) {
  27:             return courseId;
  28:         }
  29:         return courseContentResolver.resolve(course);
  30:     }
```

### [11] role=service depth=4 class=com.shy.db.service.impl.CertTemplateServiceImpl sig=getCertById(java.lang.Integer,java.lang.Boolean) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L247-L250 incomingBranch=L1088 if (signUpInfo.getCertId() != null && signUpInfo.getCertId() > 0)
```java
 247:     @Override
 248:     public ZpCert getCertById(Integer certId, Boolean needContent) {
 249:         return fillCertContent(certMapper.selectByPrimaryKey(certId), needContent);
 250:     }
```

### [12] role=component depth=4 class=com.shy.db.service.support.CourseContentResolver sig=getCourse(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L113-L123 incomingBranch=None
```java
 113:     /**
 114:      * 按协会 + 课程 id 取未删除课程，租户条件不能省。
 115:      */
 116:     public ZpTrainingCourse getCourse(Integer shId, Long courseId) {
 117:         if (shId == null || courseId == null || courseId <= 0) {
 118:             return null;
 119:         }
 120:         ZPExample example = new ZPExample(ZpTrainingCourse.class);
 121:         example.or().andEqualTo("shId", shId).andEqualTo("id", courseId).andEqualTo("deleted", false);
 122:         return courseMapper.selectByExampleLimitOne(example);
 123:     }
```

### [13] role=component depth=4 class=com.shy.db.service.support.CourseContentResolver sig=resolve(com.shy.db.entity.ZpTrainingCourse) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L40-L64 incomingBranch=None
```java
  40:     /**
  41:      * 已有课程对象时直接解析，省一次查询（内容源课程仍需回查校验同协会/未删除/一级引用）。
  42:      * 内容源课程已删时按自有内容返回自身 id，不抛异常：引用失效不能把读接口整页打挂。
  43:      */
  44:     public Long resolve(ZpTrainingCourse course) {
  45:         AssertUtils.error(course == null, "未找到课程！");
  46:         Long sourceCourseId = course.getContentSourceId();
  47:         if (sourceCourseId == null || sourceCourseId <= 0) {
  48:             // 自有内容：课时/章节直接挂在自身课程下
  49:             return course.getId();
  50:         }
  51:         ZpTrainingCourse source = getCourse(course.getShId(), sourceCourseId);
  52:         if (source == null) {
  53:             // 内容源课程已被删除（历史脏数据，或从编辑类接口直接写 deleted 绕过删除校验）：
  54:             // 读链路不再抛错，按「自有内容（当前为空）」返回，否则章节、课时、会议、学时等所有
  55:             // 依赖内容归属的接口都会整页打不开。脏的 content_source_id 由管理端取消引用或存量脚本清理
  56:             log.warn("课程内容引用失效，按自有内容返回：shId={}, courseId={}, contentSourceId={}",
  57:                     course.getShId(), course.getId(), sourceCourseId);
  58:             return course.getId();
  59:         }
  60:         // 只允许一级引用：源课程自己不能再引用别人，否则同一份内容会被二次归属
  61:         AssertUtils.error(source.getContentSourceId() != null && source.getContentSourceId() > 0,
  62:                 "被引用的课程不能再引用其他课程");
  63:         return source.getId();
  64:     }
```

### [14] role=service depth=5 class=com.shy.db.service.impl.CertTemplateServiceImpl sig=fillCertContent(com.shy.db.entity.ZpCert,java.lang.Boolean) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L258-L269 incomingBranch=L1088 if (signUpInfo.getCertId() != null && signUpInfo.getCertId() > 0)
```java
 258:     private ZpCert fillCertContent(ZpCert cert, Boolean needContent) {
 259:         if (cert != null && Boolean.TRUE.equals(needContent)) {
 260:             List<ZpCertPage> certPages = findByCertId(cert.getShId(), cert.getId(), true);
 261:             cert.setPages(certPages);
 262:             if (cert.getMultiTemplate() && cert.getDefaultPageId() != null) {
 263:                 Map<Integer, String> certNameMap = certPages.stream().filter(e -> e.getPageName() != null)
 264:                         .collect(Collectors.toMap(ZpCertPage::getId, ZpCertPage::getPageName));
 265:                 cert.setDefaultPageName(certNameMap.get(cert.getDefaultPageId()));
 266:             }
 267:         }
 268:         return cert;
 269:     }
```

### [15] role=service depth=6 class=com.shy.db.service.impl.CertTemplateServiceImpl sig=findByCertId(java.lang.Integer,java.lang.Integer,java.lang.Boolean) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L330-L348 incomingBranch=L259 if (cert != null && Boolean.TRUE.equals(needContent))
```java
 330:     @Override
 331:     public List<ZpCertPage> findByCertId(Integer shId, Integer certId, Boolean withContent) {
 332:         ZPExample example = new ZPExample(ZpCertPage.class);
 333:         example.and().andEqualTo("certId", certId).andEqualTo("shId", shId).andEqualTo("deleted", false);
 334:         example.setOrderByClause(" sort_order ");
 335:         List<ZpCertPage> pages = certPageMapper.selectByExample(example);
 336:         if (withContent && pages != null && !pages.isEmpty()) {
 337:             List<ZpCertPageContent> pageContents = findContentByCertId(shId, certId);
 338:             if (pageContents != null && !pageContents.isEmpty()) {
 339:                 Map<Integer, List<ZpCertPageContent>> contentMap = pageContents.stream().collect(groupingBy(ZpCertPageContent::getPageId));
 340:                 for (ZpCertPage page : pages) {
 341:                     if (contentMap.containsKey(page.getId())) {
 342:                         page.setCertPageContentList(contentMap.get(page.getId()));
 343:                     }
 344:                 }
 345:             }
 346:         }
 347:         return pages;
 348:     }
```

### [16] role=service depth=7 class=com.shy.db.service.impl.CertTemplateServiceImpl sig=findContentByCertId(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L350-L355 incomingBranch=L336 if (withContent && pages != null && !pages.isEmpty())
```java
 350:     @Override
 351:     public List<ZpCertPageContent> findContentByCertId(Integer shId, Integer certId) {
 352:         ZPExample example = new ZPExample(ZpCertPageContent.class);
 353:         example.and().andEqualTo("certId", certId).andEqualTo("shId", shId).andEqualTo("deleted", false);
 354:         return certPageContentMapper.selectByExample(example);
 355:     }
```
