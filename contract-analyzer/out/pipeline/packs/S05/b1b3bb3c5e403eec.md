# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::b1b3bb3c5e403eec`
- routeId: `b1b3bb3c5e403eec`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/${minaCp.name}/wx/examination/confirmResultSign`
- resolvedPath: `/mina/wx/examination/confirmResultSign`
- controller: `WxExaminationController`
- handlerSignature: `com.shy.wx.controller.WxExaminationController#confirmResultSign(com.shy.db.bo.ExaminationResultSignBo,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxExaminationController.java`
- handlerSummary: 确认考试成绩签名
- authLevel: `mina_bearer_or_legacy`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.mina-anonymous] 会员端 /mina/** 匿名准入；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.request-user] @RequestUser 当前登录用户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L20`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestUserResolver.java#L31-L70`、`xhy-common/src/main/java/com/shy/common/annotation/RequestUser.java#L14-L23`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| bo | body | com.shy.db.bo.ExaminationResultSignBo | True |  |  |
| userId | context | java.lang.Long | False |  | auth.user |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 3 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（11 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2303`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2305`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2306`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2303`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2305`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2306`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_exercise, xhy_user, zp_examination, zp_examination_result
- tablesWritten: zp_examination_result

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=UPDATE | table=zp_examination_result | operation=examinationResultMapper.confirmResultSign(result.getShId(),userId,resultId,signPic) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2317 | xmlEvidence=xhy-biz/xhy-biz-training/src/main/resources/com/shy/db/dao/ZpExaminationResultMapper.xml#L388-393
- #2 | kind=read | sqlOp=SELECT | table=zp_examination_result | operation=examinationResultMapper.getResultSignForUpdate(result.getShId(),userId,resultId) | branch=L2318 if (updated == 0) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2320 | xmlEvidence=xhy-biz/xhy-biz-training/src/main/resources/com/shy/db/dao/ZpExaminationResultMapper.xml#L395-399
- #3 | kind=read | sqlOp=SELECT | table=zp_examination_result | operation=examinationResultMapper.selectByPrimaryKey(resultId) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2328 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #4 | kind=read | sqlOp=SELECT | table=zp_examination | operation=examinationMapper.selectByPrimaryKey(examinationId) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L261 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #5 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #6 | kind=read | sqlOp=SELECT | table=xhy_exercise | operation=exerciseMapper.selectByPrimaryKey(exerciseId) | branch=L116 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L100 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(!isSignConfirmEnabled(result.getShId(),examination) || !Objects.equals(result.getExaminationType(),1),"当前考试无需签名确认！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2303
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(!Boolean.TRUE.equals(result.getCommited()),"考试尚未交卷！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2305
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(Boolean.TRUE.equals(result.getNeedCorrect()) || !getCanViewExamResult(examination),"考试成绩尚未公布！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2306
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(!XhyStorageUrlUtils.isTrustedStorageUrl(signPic),"签名图片地址不合法！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2308
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(!key.matches(ownedPrefix + "[a-zA-Z0-9-]+/[a-zA-Z0-9_-]+_signa\\.(?i:png|jpg|jpeg)"),"签名图片不属于当前考生！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2311
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L2313 if (StrUtil.isNotBlank(result.getSignPic())) | snippet=AssertUtils.error(!Objects.equals(signPic,result.getSignPic()),"考试已签名，不能重复签名！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2314
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L2318 if (updated == 0) | snippet=AssertUtils.error(!Objects.equals(signPic,savedSignPic),"考试已签名，不能重复签名！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2321
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(user == null,"未找到个人信息！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2327
- #9 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(result == null || Boolean.TRUE.equals(result.getDeleted()),"未找到考试参与记录！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2329
- #10 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(!Objects.equals(result.getUserId(),userId) || !Objects.equals(result.getShId(),user.getShId()),"无权操作该考试记录！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2330
- #11 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L262 if (examination == null) | snippet=new ValidateException("未找到考试信息！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L263

### transactions（事务边界）
- tx#1 annotation=DataSource | src=@DataSource(DataSourceType.WRITE) | classFqn=com.shy.db.service.impl.ExaminationServiceImpl | method=confirmResultSign(java.lang.Long,java.lang.Long,java.lang.String) | evidence=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2298
- tx#2 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.ExaminationServiceImpl | method=confirmResultSign(java.lang.Long,java.lang.Long,java.lang.String) | evidence=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2299

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 zp_examination_result ← operation=examinationResultMapper.confirmResultSign(result.getShId(),userId,resultId,signPic) callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2317

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 2 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxExaminationController sig=confirmResultSign(com.shy.db.bo.ExaminationResultSignBo,java.lang.Long) file=xhy-api/src/main/java/com/shy/wx/controller/WxExaminationController.java#L112-L117 incomingBranch=None
```java
 112:     @PostMapping("confirmResultSign")
 113:     @Operation(summary="确认考试成绩签名")
 114:     public Object confirmResultSign(@RequestBody @Validated ExaminationResultSignBo bo, @RequestUser Long userId) {
 115:         examinationService.confirmResultSign(userId, bo.getResultId(), bo.getSignPic());
 116:         return ResponseUtil.ok();
 117:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ExaminationServiceImpl sig=confirmResultSign(java.lang.Long,java.lang.Long,java.lang.String) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2297-L2323 incomingBranch=None
```java
2297:     @Override
2298:     @DataSource(DataSourceType.WRITE)
2299:     @Transactional(rollbackFor = Exception.class)
2300:     public void confirmResultSign(Long userId, Long resultId, String signPic) {
2301:         ZpExaminationResult result = getOwnedResult(userId, resultId);
2302:         ZpExamination examination = getExaminationById(result.getExaminationId());
2303:         AssertUtils.error(!isSignConfirmEnabled(result.getShId(), examination)
2304:                 || !Objects.equals(result.getExaminationType(), 1), "当前考试无需签名确认！");
2305:         AssertUtils.error(!Boolean.TRUE.equals(result.getCommited()), "考试尚未交卷！");
2306:         AssertUtils.error(Boolean.TRUE.equals(result.getNeedCorrect()) || !getCanViewExamResult(examination),
2307:                 "考试成绩尚未公布！");
2308:         AssertUtils.error(!XhyStorageUrlUtils.isTrustedStorageUrl(signPic), "签名图片地址不合法！");
2309:         String key = COSClientUtils.getKey(signPic);
2310:         String ownedPrefix = "shy/" + result.getShId() + "/examination/" + userId + "/";
2311:         AssertUtils.error(!key.matches(ownedPrefix + "[a-zA-Z0-9-]+/[a-zA-Z0-9_-]+_signa\\.(?i:png|jpg|jpeg)"),
2312:                 "签名图片不属于当前考生！");
2313:         if (StrUtil.isNotBlank(result.getSignPic())) {
2314:             AssertUtils.error(!Objects.equals(signPic, result.getSignPic()), "考试已签名，不能重复签名！");
2315:             return;
2316:         }
2317:         int updated = examinationResultMapper.confirmResultSign(result.getShId(), userId, resultId, signPic);
2318:         if (updated == 0) {
2319:             // 条件更新竞争失败后用当前读确认幂等，避免可重复读快照看不到另一请求刚保存的同一图片。
2320:             String savedSignPic = examinationResultMapper.getResultSignForUpdate(result.getShId(), userId, resultId);
2321:             AssertUtils.error(!Objects.equals(signPic, savedSignPic), "考试已签名，不能重复签名！");
2322:         }
2323:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ExaminationServiceImpl sig=getOwnedResult(java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L2325-L2333 incomingBranch=None
```java
2325:     private ZpExaminationResult getOwnedResult(Long userId, Long resultId) {
2326:         XhyUser user = userService.getById(userId);
2327:         AssertUtils.error(user == null, "未找到个人信息！");
2328:         ZpExaminationResult result = examinationResultMapper.selectByPrimaryKey(resultId);
2329:         AssertUtils.error(result == null || Boolean.TRUE.equals(result.getDeleted()), "未找到考试参与记录！");
2330:         AssertUtils.error(!Objects.equals(result.getUserId(), userId) || !Objects.equals(result.getShId(), user.getShId()),
2331:                 "无权操作该考试记录！");
2332:         return result;
2333:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.ExaminationServiceImpl sig=getExaminationById(java.lang.Long) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L259-L268 incomingBranch=None
```java
 259:     @Override
 260:     public ZpExamination getExaminationById(Long examinationId) {
 261:         ZpExamination examination = examinationMapper.selectByPrimaryKey(examinationId);
 262:         if (examination == null) {
 263:             throw new ValidateException("未找到考试信息！");
 264:         }
 265:         exerciseService.setExerciseInfo(examination);
 266: 
 267:         return examination;
 268:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.ExaminationServiceImpl sig=isSignConfirmEnabled(java.lang.Integer,com.shy.db.entity.ZpExamination) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L1636-L1642 incomingBranch=None
```java
1636:     private boolean isSignConfirmEnabled(Integer shId, ZpExamination examination) {
1637:         return examination != null && !Boolean.TRUE.equals(examination.getDeleted())
1638:                 && Objects.equals(shId, examination.getShId())
1639:                 && Arrays.asList(1, 4, 5).contains(examination.getType())
1640:                 && Objects.equals(examination.getDeployType(), 0)
1641:                 && Boolean.TRUE.equals(examination.getSignConfirm());
1642:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.ExaminationServiceImpl sig=getCanViewExamResult(com.shy.db.entity.ZpExamination) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L3985-L4000 incomingBranch=None
```java
3985:     private boolean getCanViewExamResult(ZpExamination examination) {
3986:         Integer deployType = examination.getDeployType();
3987:         if (deployType == null || deployType == 0) {
3988:             return true;
3989:         }
3990:         if (deployType == -1) {
3991:             return false;
3992:         }
3993:         if (deployType == 1) {
3994:             if (examination.getEndTime() == null) {
3995:                 return true;
3996:             }
3997:             return new Date().after(examination.getEndTime());
3998:         }
3999:         return true;
4000:     }
```

### [7] role=other depth=2 class=com.shy.common.util.XhyStorageUrlUtils sig=isTrustedStorageUrl(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/XhyStorageUrlUtils.java#L34-L50 incomingBranch=None
```java
  34:     public static boolean isTrustedStorageUrl(String url) {
  35:         if (StringUtils.isBlank(url)) {
  36:             return false;
  37:         }
  38:         try {
  39:             URI uri = URI.create(url.trim());
  40:             String host = StringUtils.lowerCase(uri.getHost(), Locale.ROOT);
  41:             String path = StringUtils.defaultString(uri.getPath());
  42:             return "https".equalsIgnoreCase(uri.getScheme())
  43:                     && uri.getUserInfo() == null
  44:                     && (uri.getPort() == -1 || uri.getPort() == 443)
  45:                     && TRUSTED_HOSTS.contains(host)
  46:                     && path.contains("/shy/");
  47:         } catch (Exception e) {
  48:             return false;
  49:         }
  50:     }
```

### [8] role=component depth=2 class=com.shy.common.util.COSClientUtils sig=getKey(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L335-L346 incomingBranch=None
```java
 335:     /**
 336:      * 地址存在中文编码的问题，这里需要解码
 337:      */
 338:     public static String getKey(String cosUrl) {
 339:         if(StrUtil.isBlank(cosUrl)){
 340:             return cosUrl;
 341:         }
 342:         if (cosUrl.startsWith("http") && cosUrl.contains("/shy/")) {
 343:             cosUrl = "shy/" + cosUrl.split("/shy/")[1];
 344:         }
 345:         return decodeUtf8Key(cosUrl.split("\\?")[0]);
 346:     }
```

### [9] role=service depth=3 class=com.shy.db.service.impl.UserServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116 incomingBranch=None
```java
 113:     @Override
 114:     public XhyUser getById(Long userId) {
 115:         return userQueryService.getById(userId);
 116:     }
```

### [10] role=service depth=3 class=com.shy.db.service.impl.ExerciseServiceImpl sig=setExerciseInfo(com.shy.common.itfc.ExerciseEnable) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L114-L123 incomingBranch=None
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

### [11] role=component depth=3 class=com.shy.common.util.COSClientUtils sig=decodeUtf8Key(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L348-L355 incomingBranch=None
```java
 348:     private static String decodeUtf8Key(String key) {
 349:         try {
 350:             return URLDecoder.decode(key, "UTF-8");
 351:         } catch (Exception ex) {
 352:             logger.warn("key 解码失败，继续使用原始 key，key={}", key, ex);
 353:             return key;
 354:         }
 355:     }
```

### [12] role=service depth=4 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47 incomingBranch=None
```java
  41:     @Override
  42:     public XhyUser getById(Long userId) {
  43:         if (userId == null) {
  44:             return null;
  45:         }
  46:         return userMapper.selectByPrimaryKey(userId);
  47:     }
```

### [13] role=other depth=4 class=com.shy.common.itfc.ExerciseEnable sig=getExerciseId() file=xhy-common/src/main/java/com/shy/common/itfc/ExerciseEnable.java#L12-L12 incomingBranch=None
```java
  12:     Long getExerciseId();
```

### [14] role=service depth=4 class=com.shy.db.service.impl.ExerciseServiceImpl sig=getExercise(java.lang.Long) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L98-L101 incomingBranch=L116 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0)
```java
  98:     @Override
  99:     public XhyExercise getExercise(Long exerciseId) {
 100:         return exerciseMapper.selectByPrimaryKey(exerciseId);
 101:     }
```

### [15] role=other depth=4 class=com.shy.common.itfc.ExerciseEnable sig=setOpenExercise(java.lang.Boolean) file=xhy-common/src/main/java/com/shy/common/itfc/ExerciseEnable.java#L24-L24 incomingBranch=L116 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0)
```java
  24:     void setOpenExercise(Boolean openOn);
```

### [16] role=other depth=4 class=com.shy.common.itfc.ExerciseEnable sig=setExerciseQuestionnaire(java.lang.String) file=xhy-common/src/main/java/com/shy/common/itfc/ExerciseEnable.java#L20-L20 incomingBranch=L116 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0)
```java
  20:     void setExerciseQuestionnaire(String exerciseQuestionnaire);
```

### [17] role=other depth=4 class=com.shy.common.itfc.ExerciseEnable sig=setExerciseSourceType(java.lang.Integer) file=xhy-common/src/main/java/com/shy/common/itfc/ExerciseEnable.java#L33-L34 incomingBranch=L116 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0)
```java
  33:     default void setExerciseSourceType(Integer exerciseSourceType) {
  34:     }
```

### [18] role=other depth=4 class=com.shy.common.itfc.ExerciseEnable sig=setExercisePaperIds(java.util.List) file=xhy-common/src/main/java/com/shy/common/itfc/ExerciseEnable.java#L43-L44 incomingBranch=L116 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0)
```java
  43:     default void setExercisePaperIds(List<Long> exercisePaperIds) {
  44:     }
```

### [19] role=service depth=4 class=com.shy.db.service.impl.ExerciseServiceImpl sig=parsePaperIds(java.lang.String) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L321-L326 incomingBranch=L116 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0)
```java
 321:     private List<Long> parsePaperIds(String paperIds) {
 322:         if (StringUtils.isBlank(paperIds)) {
 323:             return null;
 324:         }
 325:         return Arrays.stream(paperIds.split(",")).filter(StringUtils::isNotBlank).map(Long::valueOf).collect(Collectors.toList());
 326:     }
```
