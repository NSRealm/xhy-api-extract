# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::f9bd9d7e2c2e9b2c`
- routeId: `f9bd9d7e2c2e9b2c`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/admin/exhibition/exhibitionUsers`
- resolvedPath: `/admin/exhibition/exhibitionUsers`
- controller: `AdminExhibitionController`
- handlerSignature: `com.shy.admin.controller.AdminExhibitionController#exhibitionUsers(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.String,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminExhibitionController.java`
- handlerSummary: 展会报名人员列表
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
| exhibitionId | query | java.lang.Long | True |  |  |
| page | query | java.lang.Integer | False | 1 |  |
| keyword | query | java.lang.String | False |  |  |
| size | query | java.lang.Integer | False | 10 |  |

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
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-exhibition/src/main/java/com/shy/db/service/impl/ExhibitionServiceImpl.java#L328`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L83`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-exhibition/src/main/java/com/shy/db/service/impl/ExhibitionServiceImpl.java#L328`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L83`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_activity, xhy_point_relation, xhy_sign_up_info, xhy_sign_up_user, xhy_user, zp_cert, zp_cert_page, zp_cert_page_content, zp_exhibition
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_exhibition | operation=exhibitionMapper.selectByPrimaryKeyWithTenant(id,shId) | callSite=xhy-biz/xhy-biz-exhibition/src/main/java/com/shy/db/service/impl/ExhibitionServiceImpl.java#L326 | via=dao-method-heuristic
- #2 | kind=read | sqlOp=SELECT | table=xhy_sign_up_info | operation=signUpInfoMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L81 | via=dao-method-heuristic
- #3 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=exhibitionSignUpMapper.getExhibitionUsers(suId,keyword,exhibitionId) | callSite=xhy-biz/xhy-biz-exhibition/src/main/java/com/shy/db/service/impl/ExhibitionSignUserServiceImpl.java#L28 | xmlEvidence=xhy-biz/xhy-biz-exhibition/src/main/resources/com/shy/db/dao/ExhibitionSignUpMapper.xml#L6-33 | dynamicTags=if
- #4 | kind=read | sqlOp=SELECT | table=xhy_user | operation=exhibitionSignUpMapper.getExhibitionUsers(suId,keyword,exhibitionId) | callSite=xhy-biz/xhy-biz-exhibition/src/main/java/com/shy/db/service/impl/ExhibitionSignUserServiceImpl.java#L28 | xmlEvidence=xhy-biz/xhy-biz-exhibition/src/main/resources/com/shy/db/dao/ExhibitionSignUpMapper.xml#L6-33 | dynamicTags=if
- #5 | kind=read | sqlOp=SELECT | table=xhy_activity | operation=activityMapper.selectByPrimaryKey(activityId) | branch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType()) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #6 | kind=read | sqlOp=SELECT | table=xhy_point_relation | operation=pointRelationMapper.selectByExampleLimitOne(example) | branch=L90 if (type == SignUpTypeEnum.TRAINING.getType()) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L583 | via=dao-method-heuristic
- #7 | kind=read | sqlOp=SELECT | table=zp_cert | operation=certMapper.selectByPrimaryKey(certId) | branch=L102 if (signUpInfo.getCertId() != null) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L249 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #8 | kind=read | sqlOp=SELECT | table=zp_cert_page | operation=certPageMapper.selectByExample(example) | branch=L259 if (cert != null && Boolean.TRUE.equals(needContent)) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L335 | via=SelectByExampleMapper.selectByExample
- #9 | kind=read | sqlOp=SELECT | table=zp_cert_page_content | operation=certPageContentMapper.selectByExample(example) | branch=L336 if (withContent && pages != null && !pages.isEmpty()) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L354 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L327 if (exhibition == null) | snippet=new ValidateException("展会不存在！") | ev=xhy-biz/xhy-biz-exhibition/src/main/java/com/shy/db/service/impl/ExhibitionServiceImpl.java#L328
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L82 if (signUpInfo == null) | snippet=new ValidateException("参数错误-223") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L83

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=28 | reason=LLM 源码切片仅保留前 24/28 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- （tablesWritten 为空，无需 db_write 条目）

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 5 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminExhibitionController sig=exhibitionUsers(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.String,java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminExhibitionController.java#L191-L198 incomingBranch=None
```java
 191:     @GetMapping("exhibitionUsers")
 192:     @Operation(summary="展会报名人员列表")
 193:     public Object exhibitionUsers(@RequestShId Integer shId, @RequestParam Long exhibitionId, @RequestParam(defaultValue = "1") Integer page, String keyword,
 194:                                   @RequestParam(defaultValue = "10") Integer size) {
 195:         exhibitionService.assertExhibitionTenant(exhibitionId, shId);
 196:         Map<String, Object> map = exhibitionService.getExhibitionUsers(exhibitionId, keyword, page, size);
 197:         return ResponseUtil.ok(map);
 198:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ExhibitionServiceImpl sig=assertExhibitionTenant(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-exhibition/src/main/java/com/shy/db/service/impl/ExhibitionServiceImpl.java#L324-L330 incomingBranch=None
```java
 324:     @Override
 325:     public void assertExhibitionTenant(Long id, Integer shId) {
 326:         ZpExhibition exhibition = exhibitionMapper.selectByPrimaryKeyWithTenant(id, shId);
 327:         if (exhibition == null) {
 328:             throw new ValidateException("展会不存在！");
 329:         }
 330:     }
```

### [3] role=service depth=1 class=com.shy.db.service.impl.ExhibitionServiceImpl sig=getExhibitionUsers(java.lang.Long,java.lang.String,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-exhibition/src/main/java/com/shy/db/service/impl/ExhibitionServiceImpl.java#L420-L430 incomingBranch=None
```java
 420:     @Override
 421:     public Map<String, Object> getExhibitionUsers(Long exhibitionId, String keyword, Integer page, Integer size) {
 422:         XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(exhibitionId, SignUpTypeEnum.EXHIBITION.getType());
 423: 
 424:         PageHelper.startPage(page, size);
 425:         List<ExhibitionUserVo> users = exhibitionSignUserService.getExhibitionUsers(signUpInfo.getId(), keyword, exhibitionId);
 426:         Map<String, Object> map = new HashMap<>();
 427:         map.put("list", users);
 428:         map.put("total", ((int) PageInfo.of(users).getTotal()));
 429:         return map;
 430:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.SignUpInfoServiceImpl sig=getSignUpInfoBySubjectIdAndType(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L73-L111 incomingBranch=None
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

### [5] role=service depth=2 class=com.shy.db.service.impl.ExhibitionSignUserServiceImpl sig=getExhibitionUsers(java.lang.Long,java.lang.String,java.lang.Long) file=xhy-biz/xhy-biz-exhibition/src/main/java/com/shy/db/service/impl/ExhibitionSignUserServiceImpl.java#L26-L29 incomingBranch=None
```java
  26:     @Override
  27:     public List<ExhibitionUserVo> getExhibitionUsers(Long suId, String keyword, Long exhibitionId) {
  28:         return exhibitionSignUpMapper.getExhibitionUsers(suId, keyword, exhibitionId);
  29:     }
```

### [6] role=component depth=3 class=com.shy.db.spi.activity.ActivitySignUpReadSpiImpl sig=getSignUpInfo(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L35-L40 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
```java
  35:     @Override
  36:     public ActivitySignUpBo getSignUpInfo(Integer shId, Long activityId) {
  37:         // 与 ActivityService.getById 等价：同为 activityMapper.selectByPrimaryKey
  38:         XhyActivity activity = activityMapper.selectByPrimaryKey(activityId);
  39:         return toBo(activity);
  40:     }
```

### [7] role=other depth=3 class=com.shy.db.spi.activity.ActivitySignUpBo sig=getActivityType() file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L51-L53 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
```java
  51:     public Integer getActivityType() {
  52:         return activityType;
  53:     }
```

### [8] role=other depth=3 class=com.shy.db.spi.activity.ActivitySignUpBo sig=getAuditStatus() file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L55-L57 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
```java
  55:     public Integer getAuditStatus() {
  56:         return auditStatus;
  57:     }
```

### [9] role=service depth=3 class=com.shy.db.service.impl.UserPointServiceImpl sig=findBySubjectId(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L578-L584 incomingBranch=L90 if (type == SignUpTypeEnum.TRAINING.getType())
```java
 578:     @Override
 579:     public XhyPointRelation findBySubjectId(Long subjectId, Integer subjectType) {
 580:         ZPExample example = new ZPExample(XhyPointRelation.class);
 581:         example.and().andEqualTo("subjectId", subjectId)
 582:                 .andEqualTo("subjectType", subjectType).andEqualTo("deleted", false);
 583:         return pointRelationMapper.selectByExampleLimitOne(example);
 584:     }
```

### [10] role=service depth=3 class=com.shy.db.service.impl.CertServiceImpl sig=getCertById(java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L463-L466 incomingBranch=L102 if (signUpInfo.getCertId() != null)
```java
 463:     @Override
 464:     public ZpCert getCertById(Integer certId) {
 465:         return certTemplateService.getCertById(certId);
 466:     }
```

### [11] role=component depth=4 class=com.shy.db.spi.activity.ActivitySignUpReadSpiImpl sig=toBo(com.shy.db.entity.XhyActivity) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L94-L113 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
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

### [12] role=service depth=4 class=com.shy.db.service.impl.CertTemplateServiceImpl sig=getCertById(java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L242-L245 incomingBranch=L102 if (signUpInfo.getCertId() != null)
```java
 242:     @Override
 243:     public ZpCert getCertById(Integer certId) {
 244:         return getCertById(certId, false);
 245:     }
```

### [13] role=other depth=5 class=com.shy.db.spi.activity.ActivitySignUpBo sig=attendSubjectType(java.lang.Integer) file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L152-L155 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
```java
 152:     public ActivitySignUpBo attendSubjectType(Integer attendSubjectType) {
 153:         this.attendSubjectType = attendSubjectType;
 154:         return this;
 155:     }
```

### [14] role=other depth=5 class=com.shy.db.spi.activity.ActivitySignUpBo sig=activityEndTime(java.util.Date) file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L147-L150 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
```java
 147:     public ActivitySignUpBo activityEndTime(java.util.Date activityEndTime) {
 148:         this.activityEndTime = activityEndTime;
 149:         return this;
 150:     }
```

### [15] role=other depth=5 class=com.shy.db.spi.activity.ActivitySignUpBo sig=activityStartTime(java.util.Date) file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L142-L145 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
```java
 142:     public ActivitySignUpBo activityStartTime(java.util.Date activityStartTime) {
 143:         this.activityStartTime = activityStartTime;
 144:         return this;
 145:     }
```

### [16] role=other depth=5 class=com.shy.db.spi.activity.ActivitySignUpBo sig=title(java.lang.String) file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L137-L140 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
```java
 137:     public ActivitySignUpBo title(String title) {
 138:         this.title = title;
 139:         return this;
 140:     }
```

### [17] role=other depth=5 class=com.shy.db.spi.activity.ActivitySignUpBo sig=checkIn(java.lang.Boolean) file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L132-L135 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
```java
 132:     public ActivitySignUpBo checkIn(Boolean checkIn) {
 133:         this.checkIn = checkIn;
 134:         return this;
 135:     }
```

### [18] role=other depth=5 class=com.shy.db.spi.activity.ActivitySignUpBo sig=needSign(java.lang.Integer) file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L127-L130 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
```java
 127:     public ActivitySignUpBo needSign(Integer needSign) {
 128:         this.needSign = needSign;
 129:         return this;
 130:     }
```

### [19] role=other depth=5 class=com.shy.db.spi.activity.ActivitySignUpBo sig=signWithCode(java.lang.Boolean) file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L122-L125 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
```java
 122:     public ActivitySignUpBo signWithCode(Boolean signWithCode) {
 123:         this.signWithCode = signWithCode;
 124:         return this;
 125:     }
```

### [20] role=other depth=5 class=com.shy.db.spi.activity.ActivitySignUpBo sig=branchId(java.lang.Integer) file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L117-L120 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
```java
 117:     public ActivitySignUpBo branchId(Integer branchId) {
 118:         this.branchId = branchId;
 119:         return this;
 120:     }
```

### [21] role=other depth=5 class=com.shy.db.spi.activity.ActivitySignUpBo sig=orgId(java.lang.Integer) file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L112-L115 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
```java
 112:     public ActivitySignUpBo orgId(Integer orgId) {
 113:         this.orgId = orgId;
 114:         return this;
 115:     }
```

### [22] role=other depth=5 class=com.shy.db.spi.activity.ActivitySignUpBo sig=auditStatus(java.lang.Integer) file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L107-L110 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
```java
 107:     public ActivitySignUpBo auditStatus(Integer auditStatus) {
 108:         this.auditStatus = auditStatus;
 109:         return this;
 110:     }
```

### [23] role=other depth=5 class=com.shy.db.spi.activity.ActivitySignUpBo sig=activityType(java.lang.Integer) file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L102-L105 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
```java
 102:     public ActivitySignUpBo activityType(Integer activityType) {
 103:         this.activityType = activityType;
 104:         return this;
 105:     }
```

### [24] role=other depth=5 class=com.shy.db.spi.activity.ActivitySignUpBo sig=id(java.lang.Long) file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L97-L100 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
```java
  97:     public ActivitySignUpBo id(Long id) {
  98:         this.id = id;
  99:         return this;
 100:     }
```
