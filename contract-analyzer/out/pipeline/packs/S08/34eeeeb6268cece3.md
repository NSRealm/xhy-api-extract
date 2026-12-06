# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::34eeeeb6268cece3`
- routeId: `34eeeeb6268cece3`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/admin/examination/detail`
- resolvedPath: `/admin/examination/detail`
- controller: `AdminExaminationController`
- handlerSignature: `com.shy.admin.controller.AdminExaminationController#detail(java.lang.Integer,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminExaminationController.java`
- handlerSummary: 考试详情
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
| id | query | java.lang.Long | True |  |  |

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
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L3266`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L3266`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_exercise, zp_examination, zp_examination_setting
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_examination | operation=examinationMapper.selectByPrimaryKeyWithTenant(id,shId) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L3265 | via=dao-method-heuristic
- #2 | kind=read | sqlOp=SELECT | table=zp_examination_setting | operation=examinationSettingMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L274 | via=SelectByExampleMapper.selectByExample
- #3 | kind=read | sqlOp=SELECT | table=xhy_exercise | operation=exerciseMapper.selectByPrimaryKey(exerciseId) | branch=L116 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L100 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(examination == null,"考试不存在！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L3266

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
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminExaminationController sig=detail(java.lang.Integer,java.lang.Long) file=xhy-api/src/main/java/com/shy/admin/controller/AdminExaminationController.java#L67-L72 incomingBranch=None
```java
  67:     @GetMapping("detail")
  68:     @Operation(summary="考试详情")
  69:     public Object detail(@RequestShId Integer shId, @RequestParam Long id) {
  70:         ZpExamination examination = examinationService.getDetail(id, shId);
  71:         return ResponseUtil.ok(examination);
  72:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ExaminationServiceImpl sig=getDetail(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L3262-L3275 incomingBranch=None
```java
3262:     @Override
3263:     public ZpExamination getDetail(Long id, Integer shId) {
3264:         // 管理端必须按 id + sh_id 取考试，防止按 id 横向读取其它协会的考试配置。
3265:         ZpExamination examination = examinationMapper.selectByPrimaryKeyWithTenant(id, shId);
3266:         AssertUtils.error(examination == null, "考试不存在！");
3267:         // 练习配置（是否开启、来源、题库/试卷）存在 xhy_exercise 里，必须回填，否则 console 练习 tab 开关与选择项全部丢失
3268:         exerciseService.setExerciseInfo(examination);
3269:         List<ZpExaminationSetting> formalSetting = getExaminationSetting(id, 1);
3270:         examination.setFormalSettings(formalSetting);
3271:         List<ZpExaminationSetting> simulationSettings = getExaminationSetting(id, 0);
3272:         examination.setSimulationSettings(simulationSettings);
3273: 
3274:         return examination;
3275:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ExerciseServiceImpl sig=setExerciseInfo(com.shy.common.itfc.ExerciseEnable) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L114-L123 incomingBranch=None
```java
 114:     @Override
 115:     public void setExerciseInfo(ExerciseEnable exerciseEnable) {
 116:         if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0) {
 117:             XhyExercise exercise = getExercise(exerciseEnable.getExerciseId());
 118:             exerciseEnable.setOpenExercise(exercise.getOpenOn());
 119:             exerciseEnable.setExerciseQuestionnaire(exercise.getQuestionnaireIds());
 120:             exerciseEnable.setExerciseSourceType(exercise.getSourceType() == null ? 0 : exercise.getSourceType());
 121:             exerciseEnable.setExercisePaperIds(parsePaperIds(exercise.getPaperIds()));
 122:         }
 123:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.ExaminationServiceImpl sig=getExaminationSetting(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L270-L275 incomingBranch=None
```java
 270:     public List<ZpExaminationSetting> getExaminationSetting(Long examinationId, Integer examinationType) {
 271:         ZPExample example = new ZPExample(ZpExaminationSetting.class);
 272:         example.or().andEqualTo("examinationId", examinationId).andEqualTo("examinationType", examinationType);
 273:         example.setOrderByClause("sort_order,id");
 274:         return examinationSettingMapper.selectByExample(example);
 275:     }
```

### [5] role=other depth=3 class=com.shy.common.itfc.ExerciseEnable sig=getExerciseId() file=xhy-common/src/main/java/com/shy/common/itfc/ExerciseEnable.java#L12-L12 incomingBranch=None
```java
  12:     Long getExerciseId();
```

### [6] role=service depth=3 class=com.shy.db.service.impl.ExerciseServiceImpl sig=getExercise(java.lang.Long) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L98-L101 incomingBranch=L116 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0)
```java
  98:     @Override
  99:     public XhyExercise getExercise(Long exerciseId) {
 100:         return exerciseMapper.selectByPrimaryKey(exerciseId);
 101:     }
```

### [7] role=other depth=3 class=com.shy.common.itfc.ExerciseEnable sig=setOpenExercise(java.lang.Boolean) file=xhy-common/src/main/java/com/shy/common/itfc/ExerciseEnable.java#L24-L24 incomingBranch=L116 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0)
```java
  24:     void setOpenExercise(Boolean openOn);
```

### [8] role=other depth=3 class=com.shy.common.itfc.ExerciseEnable sig=setExerciseQuestionnaire(java.lang.String) file=xhy-common/src/main/java/com/shy/common/itfc/ExerciseEnable.java#L20-L20 incomingBranch=L116 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0)
```java
  20:     void setExerciseQuestionnaire(String exerciseQuestionnaire);
```

### [9] role=other depth=3 class=com.shy.common.itfc.ExerciseEnable sig=setExerciseSourceType(java.lang.Integer) file=xhy-common/src/main/java/com/shy/common/itfc/ExerciseEnable.java#L33-L34 incomingBranch=L116 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0)
```java
  33:     default void setExerciseSourceType(Integer exerciseSourceType) {
  34:     }
```

### [10] role=other depth=3 class=com.shy.common.itfc.ExerciseEnable sig=setExercisePaperIds(java.util.List) file=xhy-common/src/main/java/com/shy/common/itfc/ExerciseEnable.java#L43-L44 incomingBranch=L116 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0)
```java
  43:     default void setExercisePaperIds(List<Long> exercisePaperIds) {
  44:     }
```

### [11] role=service depth=3 class=com.shy.db.service.impl.ExerciseServiceImpl sig=parsePaperIds(java.lang.String) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L321-L326 incomingBranch=L116 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0)
```java
 321:     private List<Long> parsePaperIds(String paperIds) {
 322:         if (StringUtils.isBlank(paperIds)) {
 323:             return null;
 324:         }
 325:         return Arrays.stream(paperIds.split(",")).filter(StringUtils::isNotBlank).map(Long::valueOf).collect(Collectors.toList());
 326:     }
```
