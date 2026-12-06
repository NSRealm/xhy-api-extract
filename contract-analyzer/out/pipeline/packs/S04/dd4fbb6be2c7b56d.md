# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::dd4fbb6be2c7b56d`
- routeId: `dd4fbb6be2c7b56d`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/mms/skillExam/paper/pages`
- resolvedPath: `/mms/skillExam/paper/pages`
- controller: `MmsSkillExamController`
- handlerSignature: `com.shy.mms.controller.MmsSkillExamController#paperPages(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/mms/controller/MmsSkillExamController.java`
- handlerSummary: 考卷试题（大题页+字段）
- authLevel: `bearer_token_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.request-user] @RequestUser 当前登录用户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L20`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestUserResolver.java#L31-L70`、`xhy-common/src/main/java/com/shy/common/annotation/RequestUser.java#L14-L23`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | query | java.lang.Integer | True |  |  |
| paperId | query | java.lang.Long | True |  |  |
| signUserId | query | java.lang.Long | True |  |  |
| userId | context | java.lang.Long | False |  | auth.user |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 403 | json | application/json |  |
| 2 | return | 200 | 0 | json | application/json |  |
| 3 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 4 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 6 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（5 处） |
证据：
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1392`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1394`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L391`
  - responses[6].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1392`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1394`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L391`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_form_answer, xhy_form_field, xhy_form_page, xhy_global_form_config, xhy_sign_up_info, xhy_sign_up_user, xhy_skill_exam_paper, xhy_skill_exam_score, xhy_skill_exam_user, xhy_skill_examiner
- tablesWritten: xhy_skill_exam_user

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_skill_exam_paper | operation=skillExamPaperMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L390 | via=dao-method-heuristic
- #2 | kind=read | sqlOp=SELECT | table=xhy_skill_examiner | operation=skillExaminerMapper.selectCountByExample(example) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L756 | via=SelectCountByExampleMapper.selectCountByExample
- #3 | kind=read | sqlOp=SELECT | table=xhy_skill_examiner | operation=skillExaminerMapper.selectCountByExample(example) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L745 | via=SelectCountByExampleMapper.selectCountByExample
- #4 | kind=read | sqlOp=SELECT | table=xhy_form_page | operation=pageMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L995 | via=SelectByExampleMapper.selectByExample
- #5 | kind=read | sqlOp=SELECT | table=xhy_skill_exam_score | operation=skillExamScoreMapper.selectByExample(scoreExample) | branch=L1399 if (CollUtil.isNotEmpty(pages)) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1498 | via=SelectByExampleMapper.selectByExample
- #6 | kind=read | sqlOp=SELECT | table=xhy_skill_exam_user | operation=skillExamUserMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2529 | via=dao-method-heuristic
- #7 | kind=write | sqlOp=DML | table=xhy_skill_exam_user | operation=skillExamUserMapper.insertSelective(examUser) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2545 | via=InsertSelectiveMapper.insertSelective
- #8 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=signUpUserMapper.selectByPrimaryKey(id) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L84 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #9 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | branch=L1399 if (CollUtil.isNotEmpty(pages)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227 | via=SelectByExampleMapper.selectByExample
- #10 | kind=read | sqlOp=SELECT | table=xhy_sign_up_info | operation=signUpInfoMapper.selectByPrimaryKey(id) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L61 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #11 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L1399 if (CollUtil.isNotEmpty(pages)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36 | via=SelectByExampleMapper.selectByExample
- #12 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L1399 if (CollUtil.isNotEmpty(pages)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample
- #13 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | branch=L1399 if (CollUtil.isNotEmpty(pages)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(!isExaminer(shId,examinerUserId),"无考评权限！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1392
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(paper.getFormId() == null,"考卷未配置打分表单！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1394
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(paper == null,"未找到考卷！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L391
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(!isExaminer(shId,examinerUserId),"无考评权限！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1352
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(signUpUser == null || !Objects.equals(signUpUser.getShId(),shId),"考生报名记录不存在！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1355
- #6 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.SkillExamServiceImpl | method=getOrCreateExamUser(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long) | evidence=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1350

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49
- ev#2 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#3 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#4 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=32 | reason=LLM 源码切片仅保留前 24/32 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_skill_exam_user ← operation=skillExamUserMapper.insertSelective(examUser) callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2545

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 5 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 403, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.mms.controller.MmsSkillExamController sig=paperPages(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long) file=xhy-api/src/main/java/com/shy/mms/controller/MmsSkillExamController.java#L73-L83 incomingBranch=None
```java
  73:     @GetMapping("/paper/pages")
  74:     @Operation(summary = "考卷试题（大题页+字段）")
  75:     public Object paperPages(@RequestParam Integer shId,
  76:                              @RequestParam Long paperId,
  77:                              @RequestParam Long signUserId,
  78:                              @RequestUser Long userId) {
  79:         if (!skillExamService.isPaperExaminer(shId, paperId, userId)) {
  80:             return ResponseUtil.fail(403, "无考评权限");
  81:         }
  82:         return ResponseUtil.ok(skillExamService.getPaperPagesForScore(shId, paperId, signUserId, userId));
  83:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.SkillExamServiceImpl sig=isPaperExaminer(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L759-L766 incomingBranch=None
```java
 759:     @Override
 760:     public boolean isPaperExaminer(Integer shId, Long paperId, Long userId) {
 761:         if (shId == null || paperId == null || userId == null) {
 762:             return false;
 763:         }
 764:         XhySkillExamPaper paper = getPaperDetail(paperId, shId);
 765:         return isExamExaminer(shId, paper.getExamId(), userId);
 766:     }
```

### [3] role=service depth=1 class=com.shy.db.service.impl.SkillExamServiceImpl sig=getPaperPagesForScore(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1390-L1422 incomingBranch=None
```java
1390:     @Override
1391:     public Map<String, Object> getPaperPagesForScore(Integer shId, Long paperId, Long signUserId, Long examinerUserId) {
1392:         AssertUtils.error(!isExaminer(shId, examinerUserId), "无考评权限！");
1393:         XhySkillExamPaper paper = getPaperDetail(paperId, shId);
1394:         AssertUtils.error(paper.getFormId() == null, "考卷未配置打分表单！");
1395:         XhySkillExamUser examUser = getOrCreateExamUser(shId, paperId, signUserId, examinerUserId);
1396: 
1397:         List<XhyFormPage> pages = formService.getPageList(shId, paper.getFormId());
1398:         List<Map<String, Object>> pageList = new ArrayList<>();
1399:         if (CollUtil.isNotEmpty(pages)) {
1400:             for (XhyFormPage page : pages) {
1401:                 Map<String, Object> pageMap = new HashMap<>(8);
1402:                 pageMap.put("id", page.getId());
1403:                 pageMap.put("pageName", page.getPageName());
1404:                 pageMap.put("scoreLimit", page.getScoreLimit());
1405:                 pageMap.put("scoreMin", page.getScoreMin());
1406:                 pageMap.put("sortOrder", page.getSortOrder());
1407:                 pageMap.put("flag", page.getFlag());
1408:                 pageMap.put("fields", loadPageFieldsWithLock(shId, paper, examUser, page.getId(), examinerUserId));
1409:                 pageList.add(pageMap);
1410:             }
1411:         }
1412: 
1413:         Map<String, Object> result = new HashMap<>(4);
1414:         result.put("formId", paper.getFormId());
1415:         result.put("paperId", paper.getId());
1416:         result.put("paperTitle", paper.getTitle());
1417:         result.put("passScore", paper.getPassScore());
1418:         result.put("fullScore", paper.getFullScore());
1419:         result.put("scoreStatus", examUser.getScoreStatus());
1420:         result.put("pages", pageList);
1421:         return result;
1422:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.SkillExamServiceImpl sig=getPaperDetail(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L386-L393 incomingBranch=None
```java
 386:     @Override
 387:     public XhySkillExamPaper getPaperDetail(Long paperId, Integer shId) {
 388:         ZPExample example = new ZPExample(XhySkillExamPaper.class);
 389:         example.and().andEqualTo("id", paperId).andEqualTo("shId", shId).andEqualTo("deleted", false);
 390:         XhySkillExamPaper paper = skillExamPaperMapper.selectByExampleLimitOne(example);
 391:         AssertUtils.error(paper == null, "未找到考卷！");
 392:         return paper;
 393:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.SkillExamServiceImpl sig=isExamExaminer(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L748-L757 incomingBranch=None
```java
 748:     @Override
 749:     public boolean isExamExaminer(Integer shId, Long examId, Long userId) {
 750:         if (shId == null || examId == null || userId == null) {
 751:             return false;
 752:         }
 753:         ZPExample example = new ZPExample(XhySkillExaminer.class);
 754:         example.and().andEqualTo("shId", shId).andEqualTo("examId", examId)
 755:                 .andEqualTo("userId", userId).andEqualTo("deleted", false);
 756:         return skillExaminerMapper.selectCountByExample(example) > 0;
 757:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.SkillExamServiceImpl sig=isExaminer(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L736-L746 incomingBranch=None
```java
 736:     @Override
 737:     public boolean isExaminer(Integer shId, Long userId) {
 738:         if (shId == null || userId == null) {
 739:             return false;
 740:         }
 741:         // 仅关联了批次（examId 非空）的考评员才有效；旧全局数据视为无效
 742:         ZPExample example = new ZPExample(XhySkillExaminer.class);
 743:         example.and().andEqualTo("shId", shId).andEqualTo("userId", userId)
 744:                 .andEqualTo("deleted", false).andIsNotNull("examId");
 745:         return skillExaminerMapper.selectCountByExample(example) > 0;
 746:     }
```

### [7] role=service depth=2 class=com.shy.db.service.impl.SkillExamServiceImpl sig=getOrCreateExamUser(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1349-L1358 incomingBranch=None
```java
1349:     @Override
1350:     @Transactional(rollbackFor = Exception.class)
1351:     public XhySkillExamUser getOrCreateExamUser(Integer shId, Long paperId, Long signUserId, Long examinerUserId) {
1352:         AssertUtils.error(!isExaminer(shId, examinerUserId), "无考评权限！");
1353:         XhySkillExamPaper paper = getPaperDetail(paperId, shId);
1354:         XhySignUpUser signUpUser = signUpUserService.getById(signUserId);
1355:         AssertUtils.error(signUpUser == null || !Objects.equals(signUpUser.getShId(), shId), "考生报名记录不存在！");
1356:         // 正常应在报名成功时已创建；此处兜底
1357:         return createExamUserIfAbsent(shId, paper.getExamId(), signUpUser);
1358:     }
```

### [8] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=getPageList(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L989-L996 incomingBranch=None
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

### [9] role=service depth=2 class=com.shy.db.service.impl.SkillExamServiceImpl sig=loadPageFieldsWithLock(java.lang.Integer,com.shy.db.entity.XhySkillExamPaper,com.shy.db.entity.XhySkillExamUser,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1483-L1509 incomingBranch=L1399 if (CollUtil.isNotEmpty(pages))
```java
1483:     /**
1484:      * 加载某页打分字段，并标记已评字段只读（合评占坑后不可再改）
1485:      */
1486:     private List<FormFieldBo> loadPageFieldsWithLock(Integer shId, XhySkillExamPaper paper, XhySkillExamUser examUser,
1487:                                                      Long pageId, Long examinerUserId) {
1488:         Map<Long, List<List<FormFieldBo>>> withAnswer = formService.getFieldsWithAnswer(
1489:                 shId, paper.getFormId(), examUser.getId(), false);
1490:         List<FormFieldBo> fields = new ArrayList<>();
1491:         if (withAnswer != null && withAnswer.containsKey(pageId) && CollUtil.isNotEmpty(withAnswer.get(pageId))) {
1492:             fields.addAll(withAnswer.get(pageId).get(0));
1493:         }
1494: 
1495:         ZPExample scoreExample = new ZPExample(XhySkillExamScore.class);
1496:         scoreExample.and().andEqualTo("examUserId", examUser.getId()).andEqualTo("paperId", paper.getId())
1497:                 .andEqualTo("pageId", pageId).andEqualTo("deleted", false);
1498:         Map<Long, XhySkillExamScore> scoreByField = skillExamScoreMapper.selectByExample(scoreExample).stream()
1499:                 .filter(s -> s.getFieldId() != null)
1500:                 .collect(Collectors.toMap(XhySkillExamScore::getFieldId, s -> s, (a, b) -> a));
1501: 
1502:         for (FormFieldBo field : fields) {
1503:             // 字段一旦有评分记录即锁定（含本人），选项只读回显，不可再次提交
1504:             if (scoreByField.containsKey(field.getId())) {
1505:                 field.setEditable(false);
1506:             }
1507:         }
1508:         return fields;
1509:     }
```

### [10] role=service depth=3 class=com.shy.db.service.impl.SignUpUserServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L144-L147 incomingBranch=None
```java
 144:     @Override
 145:     public XhySignUpUser getById(Long id) {
 146:         return signUpUserBasicService.getById(id);
 147:     }
```

### [11] role=service depth=3 class=com.shy.db.service.impl.SkillExamServiceImpl sig=createExamUserIfAbsent(java.lang.Integer,java.lang.Long,com.shy.db.entity.XhySignUpUser) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2522-L2547 incomingBranch=None
```java
2522:     /**
2523:      * 幂等创建考生拓展记录（exam + signUser 维度）
2524:      */
2525:     private XhySkillExamUser createExamUserIfAbsent(Integer shId, Long examId, XhySignUpUser signUpUser) {
2526:         ZPExample example = new ZPExample(XhySkillExamUser.class);
2527:         example.and().andEqualTo("examId", examId).andEqualTo("signUserId", signUpUser.getId())
2528:                 .andEqualTo("deleted", false);
2529:         XhySkillExamUser examUser = skillExamUserMapper.selectByExampleLimitOne(example);
2530:         if (examUser != null) {
2531:             return examUser;
2532:         }
2533:         examUser = new XhySkillExamUser();
2534:         examUser.setId(SequenceUtils.getLongSequence());
2535:         examUser.setShId(shId);
2536:         examUser.setExamId(examId);
2537:         examUser.setSignUserId(signUpUser.getId());
2538:         examUser.setUserId(signUpUser.getUserId());
2539:         examUser.setAdmissionNo(resolveAdmissionNo(shId, signUpUser));
2540:         examUser.setScoreStatus(0);
2541:         examUser.setDeleted(false);
2542:         Date now = new Date();
2543:         examUser.setCreateTime(now);
2544:         examUser.setUpdateTime(now);
2545:         skillExamUserMapper.insertSelective(examUser);
2546:         return examUser;
2547:     }
```

### [12] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getFieldsWithAnswer(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2752-L2767 incomingBranch=L1399 if (CollUtil.isNotEmpty(pages))
```java
2752:     @Override
2753:     public Map<Long, List<List<FormFieldBo>>> getFieldsWithAnswer(Integer shId, Long formId, Long recordId, Boolean onlyShow) {
2754:         List<XhyFormField> fields = getFields(shId, formId, onlyShow);
2755:         Map<Long, List<XhyFormAnswer>> ansMap = getAnsByRecordId(shId, formId, recordId);
2756:         // pageId -> idx -> field
2757:         //把表单字段转换成多份
2758:         Map<Long, Map<Integer, List<FormFieldBo>>> pageMap = fields.stream()
2759:                 .flatMap(e -> getPageFieldStream(ansMap, e))
2760:                 .collect(Collectors.groupingBy(FormFieldBo::getPageId,Collectors.groupingBy(FormFieldBo::getIdx,Collectors.toList())));
2761:         // ansMap结构：pageId -> 答案数组
2762:         //将当前记录的answer转换成pageId -> idx -> fieldId -> answer[]
2763:         Map<Long, Map<Integer, Map<Long, List<FormAnswerItem>>>> pageIdxFieldAnsMap = ansMap.entrySet().stream()
2764:                 .collect(Collectors.toMap(Map.Entry::getKey, e -> ansToFieldList(e.getValue())));
2765:         // pageId -> field[][]
2766:         return pageMap.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, e -> getPageAnswers(pageIdxFieldAnsMap, e)));
2767:     }
```

### [13] role=service depth=4 class=com.shy.db.service.impl.SignUpUserBasicServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L82-L85 incomingBranch=None
```java
  82:     @Override
  83:     public XhySignUpUser getById(Long id) {
  84:         return signUpUserMapper.selectByPrimaryKey(id);
  85:     }
```

### [14] role=other depth=4 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=None
```java
  95:     /**
  96:      * 产生下一个ID
  97:      *
  98:      * @return long
  99:      */
 100:     public static synchronized long getLongSequence() {
 101:         long nowTime = getNowTime();
 102:         if (nowTime < lastStamp) {
 103:             throw new RuntimeException("Clock moved backwards.  Refusing to generate id");
 104:         }
 105: 
 106:         if (nowTime == lastStamp) {
 107:             // 相同毫秒内，序列号自增
 108:             sequence = (sequence + 1) & MAX_SEQUENCE;
 109:             // 同一毫秒的序列数已经达到最大
 110:             if (sequence == 0L) {
 111:                 nowTime = getNextMill();
 112:             }
 113:         } else {
 114:             // 不同毫秒内，序列号置为0
 115:             sequence = 0L;
 116:         }
 117: 
 118:         lastStamp = nowTime;
 119:         // 时间戳部分
 120:         return (nowTime - START_STAMP) << TIMESTAMP_LEFT
 121:                 // 应用标识部分
 122:                 | appId << APP_LEFT
 123:                 // 序列号部分
 124:                 | sequence;
 125:     }
```

### [15] role=service depth=4 class=com.shy.db.service.impl.SkillExamServiceImpl sig=resolveAdmissionNo(java.lang.Integer,com.shy.db.entity.XhySignUpUser) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2446-L2452 incomingBranch=None
```java
2446:     private String resolveAdmissionNo(Integer shId, XhySignUpUser signUpUser) {
2447:         XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(signUpUser.getSuId());
2448:         if (signUpInfo == null || signUpInfo.getFormId() == null) {
2449:             return null;
2450:         }
2451:         return resolveAdmissionNo(shId, signUpInfo.getFormId(), signUpUser.getId());
2452:     }
```

### [16] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230 incomingBranch=L1399 if (CollUtil.isNotEmpty(pages))
```java
 226:     @Override
 227:     public List<XhyFormField> getFields(Integer shId, Long formId, Boolean onlyShow) {
 228:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
 229:         return formQueryService.getFields(shId, formId, onlyShow);
 230:     }
```

### [17] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getAnsByRecordId(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1213-L1231 incomingBranch=L1399 if (CollUtil.isNotEmpty(pages))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getPageFieldStream(java.util.Map,com.shy.db.entity.XhyFormField) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2788-L2802 incomingBranch=L1399 if (CollUtil.isNotEmpty(pages))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=ansToFieldList(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2782-L2786 incomingBranch=L1399 if (CollUtil.isNotEmpty(pages))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getPageAnswers(java.util.Map,java.util.Map.Entry) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2769-L2773 incomingBranch=L1399 if (CollUtil.isNotEmpty(pages))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=other depth=5 class=com.shy.common.util.SequenceUtils sig=getNowTime() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171 incomingBranch=None
```java
 169:     private static long getNowTime() {
 170:         return System.currentTimeMillis();
 171:     }
```

### [22] role=other depth=5 class=com.shy.common.util.SequenceUtils sig=getNextMill() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167 incomingBranch=L110 if (sequence == 0L)
```java
 161:     private static long getNextMill() {
 162:         long mill = getNowTime();
 163:         while (mill <= lastStamp) {
 164:             mill = getNowTime();
 165:         }
 166:         return mill;
 167:     }
```

### [23] role=service depth=5 class=com.shy.db.service.impl.SignUpInfoServiceImpl sig=getSignUpInfoById(java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L59-L62 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=5 class=com.shy.db.service.impl.SkillExamServiceImpl sig=resolveAdmissionNo(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2454-L2472 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
