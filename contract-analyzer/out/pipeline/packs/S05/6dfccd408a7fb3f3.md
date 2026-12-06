# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::6dfccd408a7fb3f3`
- routeId: `6dfccd408a7fb3f3`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/${minaCp.name}/wx/continueEducation/courseDetail`
- resolvedPath: `/mina/wx/continueEducation/courseDetail`
- controller: `WxContinueEducationController`
- handlerSignature: `com.shy.wx.controller.WxContinueEducationController#courseDetail(java.lang.Integer,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxContinueEducationController.java`
- handlerSummary: 获取课程详情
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
| courseId | query | java.lang.Long | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（2 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L516`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L83`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_activity, xhy_point_relation, xhy_sign_up_fee, xhy_sign_up_info, zp_cert, zp_cert_page, zp_cert_page_content, zp_training_course
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_training_course | operation=courseMapper.selectByPrimaryKey(id) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L513 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=xhy_sign_up_info | operation=signUpInfoMapper.selectByExampleLimitOne(example) | branch=L514 if (withFee) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L81 | via=dao-method-heuristic
- #3 | kind=read | sqlOp=SELECT | table=xhy_sign_up_fee | operation=feeMapper.selectByExampleLimitOne(example) | branch=L514 if (withFee) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpFeeQuerySupport.java#L52 | via=dao-method-heuristic
- #4 | kind=read | sqlOp=SELECT | table=xhy_activity | operation=activityMapper.selectByPrimaryKey(activityId) | branch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType()) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #5 | kind=read | sqlOp=SELECT | table=xhy_point_relation | operation=pointRelationMapper.selectByExampleLimitOne(example) | branch=L90 if (type == SignUpTypeEnum.TRAINING.getType()) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L583 | via=dao-method-heuristic
- #6 | kind=read | sqlOp=SELECT | table=zp_cert | operation=certMapper.selectByPrimaryKey(certId) | branch=L102 if (signUpInfo.getCertId() != null) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L249 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #7 | kind=read | sqlOp=SELECT | table=zp_cert_page | operation=certPageMapper.selectByExample(example) | branch=L259 if (cert != null && Boolean.TRUE.equals(needContent)) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L335 | via=SelectByExampleMapper.selectByExample
- #8 | kind=read | sqlOp=SELECT | table=zp_cert_page_content | operation=certPageContentMapper.selectByExample(example) | branch=L336 if (withContent && pages != null && !pages.isEmpty()) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L354 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L515 if (course == null) | snippet=new ValidateException("未找到课程信息！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L516
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L82 if (signUpInfo == null) | snippet=new ValidateException("参数错误-223") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L83

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=29 | reason=LLM 源码切片仅保留前 24/29 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- （tablesWritten 为空，无需 db_write 条目）

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 7 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxContinueEducationController sig=courseDetail(java.lang.Integer,java.lang.Long) file=xhy-api/src/main/java/com/shy/wx/controller/WxContinueEducationController.java#L79-L83 incomingBranch=None
```java
  79:     @GetMapping("courseDetail")
  80:     @Operation(summary = "获取课程详情")
  81:     public Object courseDetail(@RequestParam Integer shId, @RequestParam Long courseId) {
  82:         return ResponseUtil.ok(continueEducationService.courseDetail(shId, courseId));
  83:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ContinueEducationServiceImpl sig=courseDetail(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ContinueEducationServiceImpl.java#L466-L469 incomingBranch=None
```java
 466:     @Override
 467:     public ZpTrainingCourse courseDetail(Integer shId, Long courseId) {
 468:         return trainingService.getByIdWithFee(courseId, false);
 469:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.TrainingServiceImpl sig=getByIdWithFee(java.lang.Long,boolean) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L511-L526 incomingBranch=None
```java
 511:     @Override
 512:     public ZpTrainingCourse getByIdWithFee(Long id, boolean withFee) {
 513:         ZpTrainingCourse course = courseMapper.selectByPrimaryKey(id);
 514:         if(withFee){
 515:             if (course == null) {
 516:                 throw new ValidateException("未找到课程信息！");
 517:             }
 518:             XhySignUpFee signUpFee = signUpInfoService.getSignUpFeeBySubjectIdAndType(id, 2);
 519:             if (signUpFee != null) {
 520:                 course.setFee(signUpFee.getMemberFee());
 521:                 course.setNoMemberFee(signUpFee.getNoMemberFee());
 522:             }
 523:         }
 524: 
 525:         return course;
 526:     }
```

### [4] role=service depth=3 class=com.shy.db.service.impl.SignUpInfoServiceImpl sig=getSignUpFeeBySubjectIdAndType(java.lang.Long,int) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L150-L154 incomingBranch=L514 if (withFee)
```java
 150:     @Override
 151:     public XhySignUpFee getSignUpFeeBySubjectIdAndType(Long subjectId, int type) {
 152:         XhySignUpInfo signUpInfo = getSignUpInfoBySubjectIdAndType(subjectId, type);
 153:         return signUpFeeQuerySupport.getExistBySuId(signUpInfo.getId());
 154:     }
```

### [5] role=service depth=4 class=com.shy.db.service.impl.SignUpInfoServiceImpl sig=getSignUpInfoBySubjectIdAndType(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L73-L111 incomingBranch=L514 if (withFee)
```java
  73:     /**
  74:      * @param type  1 活动 2 培训  3 考试 4 展会
  75:      */
  76:     @Override
  77:     public XhySignUpInfo getSignUpInfoBySubjectIdAndType(Long subjectId, Integer type) {
  78:         ZPExample example = new ZPExample(XhySignUpInfo.class);
  79:         example.or().andEqualTo("subjectId", subjectId)
  80:                 .andEqualTo("type", type);
  81:         XhySignUpInfo signUpInfo = signUpInfoMapper.selectByExampleLimitOne(example);
  82:         if (signUpInfo == null) {
  83:             throw new ValidateException("参数错误-223");
  84:         }
  85:         signUpInfo.setAuditStatus(1);
  86:         if (type == SignUpTypeEnum.ACTIVITY.getType()) {
  87:             ActivitySignUpBo activity = activitySignUpReadSpi.getSignUpInfo(signUpInfo.getShId(), subjectId);
  88:             signUpInfo.setActivityType(activity.getActivityType());
  89:             signUpInfo.setAuditStatus(activity.getAuditStatus());
  90:         } else if (type == SignUpTypeEnum.TRAINING.getType()){
  91:             XhyPointRelation pointRelation = userPointService.findBySubjectId(signUpInfo.getSubjectId(), UserPointEnum.ONLINE_CLASS_ROOM.getAutoType());
  92:             if (pointRelation != null) {
  93:                 signUpInfo.setPointRuleId(pointRelation.getPointRuleId());
  94:             }
  95:         } else if (type == SignUpTypeEnum.EXAM.getType()) {
  96:             XhyPointRelation pointRelation = userPointService.findBySubjectId(signUpInfo.getSubjectId(), UserPointEnum.EXAM.getAutoType());
  97:             if (pointRelation != null) {
  98:                 signUpInfo.setPointRuleId(pointRelation.getPointRuleId());
  99:             }
 100:         }
 101:         //获取证书名称
 102:         if(signUpInfo.getCertId() != null){
 103:             ZpCert cert = certService.getCertById(signUpInfo.getCertId());
 104:             signUpInfo.setCertName(cert == null ? null : cert.getCertName());
 105:         }
 106:         if(signUpInfo.getNeedCertId() != null){
 107:             ZpCert cert = certService.getCertById(signUpInfo.getNeedCertId());
 108:             signUpInfo.setNeedCertName(cert == null ? null : cert.getCertName());
 109:         }
 110:         return signUpInfo;
 111:     }
```

### [6] role=component depth=4 class=com.shy.db.service.support.SignUpFeeQuerySupport sig=getExistBySuId(java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpFeeQuerySupport.java#L45-L53 incomingBranch=L514 if (withFee)
```java
  45:     /**
  46:      * 按报名单取任一条票种（未删除）
  47:      * （搬自 SignUpFeeServiceImpl#getExistBySuId）
  48:      */
  49:     public XhySignUpFee getExistBySuId(Long suId) {
  50:         ZPExample example = new ZPExample(XhySignUpFee.class);
  51:         example.or().andEqualTo("suId", suId).andEqualTo("deleted", 0);
  52:         return feeMapper.selectByExampleLimitOne(example);
  53:     }
```

### [7] role=component depth=5 class=com.shy.db.spi.activity.ActivitySignUpReadSpiImpl sig=getSignUpInfo(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L35-L40 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
```java
  35:     @Override
  36:     public ActivitySignUpBo getSignUpInfo(Integer shId, Long activityId) {
  37:         // 与 ActivityService.getById 等价：同为 activityMapper.selectByPrimaryKey
  38:         XhyActivity activity = activityMapper.selectByPrimaryKey(activityId);
  39:         return toBo(activity);
  40:     }
```

### [8] role=other depth=5 class=com.shy.db.spi.activity.ActivitySignUpBo sig=getActivityType() file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L51-L53 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
```java
  51:     public Integer getActivityType() {
  52:         return activityType;
  53:     }
```

### [9] role=other depth=5 class=com.shy.db.spi.activity.ActivitySignUpBo sig=getAuditStatus() file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L55-L57 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
```java
  55:     public Integer getAuditStatus() {
  56:         return auditStatus;
  57:     }
```

### [10] role=service depth=5 class=com.shy.db.service.impl.UserPointServiceImpl sig=findBySubjectId(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L578-L584 incomingBranch=L90 if (type == SignUpTypeEnum.TRAINING.getType())
```java
 578:     @Override
 579:     public XhyPointRelation findBySubjectId(Long subjectId, Integer subjectType) {
 580:         ZPExample example = new ZPExample(XhyPointRelation.class);
 581:         example.and().andEqualTo("subjectId", subjectId)
 582:                 .andEqualTo("subjectType", subjectType).andEqualTo("deleted", false);
 583:         return pointRelationMapper.selectByExampleLimitOne(example);
 584:     }
```

### [11] role=service depth=5 class=com.shy.db.service.impl.CertServiceImpl sig=getCertById(java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L463-L466 incomingBranch=L102 if (signUpInfo.getCertId() != null)
```java
 463:     @Override
 464:     public ZpCert getCertById(Integer certId) {
 465:         return certTemplateService.getCertById(certId);
 466:     }
```

### [12] role=component depth=6 class=com.shy.db.spi.activity.ActivitySignUpReadSpiImpl sig=toBo(com.shy.db.entity.XhyActivity) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L94-L113 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
```java
  94:     private ActivitySignUpBo toBo(XhyActivity activity) {
  95:         if (activity == null) {
  96:             return null;
  97:         }
  98:         // 参与主体类型在实现侧按 activityType 映射好，报名域不感知 ActivityTypeEnum
  99:         UserAttendSubjectTypeEnum attendType = ActivityTypeEnum.getAttendEnumByType(activity.getActivityType());
 100:         return new ActivitySignUpBo()
 101:                 .id(activity.getId().longValue())
 102:                 .activityType(activity.getActivityType())
 103:                 .auditStatus(activity.getAuditStatus())
 104:                 .orgId(activity.getOrgId())
 105:                 .branchId(activity.getBranchId())
 106:                 .signWithCode(activity.getSignWithCode())
 107:                 .needSign(activity.getNeedSign())
 108:                 .checkIn(activity.getCheckIn())
 109:                 .title(activity.getTitle())
 110:                 .activityStartTime(activity.getActivityStartTime())
 111:                 .activityEndTime(activity.getActivityEndTime())
 112:                 .attendSubjectType(attendType == null ? null : attendType.getType());
 113:     }
```

### [13] role=service depth=6 class=com.shy.db.service.impl.CertTemplateServiceImpl sig=getCertById(java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L242-L245 incomingBranch=L102 if (signUpInfo.getCertId() != null)
```java
 242:     @Override
 243:     public ZpCert getCertById(Integer certId) {
 244:         return getCertById(certId, false);
 245:     }
```

### [14] role=other depth=7 class=com.shy.db.spi.activity.ActivitySignUpBo sig=attendSubjectType(java.lang.Integer) file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L152-L155 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
```java
 152:     public ActivitySignUpBo attendSubjectType(Integer attendSubjectType) {
 153:         this.attendSubjectType = attendSubjectType;
 154:         return this;
 155:     }
```

### [15] role=other depth=7 class=com.shy.db.spi.activity.ActivitySignUpBo sig=activityEndTime(java.util.Date) file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L147-L150 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
```java
 147:     public ActivitySignUpBo activityEndTime(java.util.Date activityEndTime) {
 148:         this.activityEndTime = activityEndTime;
 149:         return this;
 150:     }
```

### [16] role=other depth=7 class=com.shy.db.spi.activity.ActivitySignUpBo sig=activityStartTime(java.util.Date) file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L142-L145 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
```java
 142:     public ActivitySignUpBo activityStartTime(java.util.Date activityStartTime) {
 143:         this.activityStartTime = activityStartTime;
 144:         return this;
 145:     }
```

### [17] role=other depth=7 class=com.shy.db.spi.activity.ActivitySignUpBo sig=title(java.lang.String) file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L137-L140 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
```java
 137:     public ActivitySignUpBo title(String title) {
 138:         this.title = title;
 139:         return this;
 140:     }
```

### [18] role=other depth=7 class=com.shy.db.spi.activity.ActivitySignUpBo sig=checkIn(java.lang.Boolean) file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L132-L135 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
```java
 132:     public ActivitySignUpBo checkIn(Boolean checkIn) {
 133:         this.checkIn = checkIn;
 134:         return this;
 135:     }
```

### [19] role=other depth=7 class=com.shy.db.spi.activity.ActivitySignUpBo sig=needSign(java.lang.Integer) file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L127-L130 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
```java
 127:     public ActivitySignUpBo needSign(Integer needSign) {
 128:         this.needSign = needSign;
 129:         return this;
 130:     }
```

### [20] role=other depth=7 class=com.shy.db.spi.activity.ActivitySignUpBo sig=signWithCode(java.lang.Boolean) file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L122-L125 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
```java
 122:     public ActivitySignUpBo signWithCode(Boolean signWithCode) {
 123:         this.signWithCode = signWithCode;
 124:         return this;
 125:     }
```

### [21] role=other depth=7 class=com.shy.db.spi.activity.ActivitySignUpBo sig=branchId(java.lang.Integer) file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L117-L120 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
```java
 117:     public ActivitySignUpBo branchId(Integer branchId) {
 118:         this.branchId = branchId;
 119:         return this;
 120:     }
```

### [22] role=other depth=7 class=com.shy.db.spi.activity.ActivitySignUpBo sig=orgId(java.lang.Integer) file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L112-L115 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
```java
 112:     public ActivitySignUpBo orgId(Integer orgId) {
 113:         this.orgId = orgId;
 114:         return this;
 115:     }
```

### [23] role=other depth=7 class=com.shy.db.spi.activity.ActivitySignUpBo sig=auditStatus(java.lang.Integer) file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L107-L110 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
```java
 107:     public ActivitySignUpBo auditStatus(Integer auditStatus) {
 108:         this.auditStatus = auditStatus;
 109:         return this;
 110:     }
```

### [24] role=other depth=7 class=com.shy.db.spi.activity.ActivitySignUpBo sig=activityType(java.lang.Integer) file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L102-L105 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
```java
 102:     public ActivitySignUpBo activityType(Integer activityType) {
 103:         this.activityType = activityType;
 104:         return this;
 105:     }
```
