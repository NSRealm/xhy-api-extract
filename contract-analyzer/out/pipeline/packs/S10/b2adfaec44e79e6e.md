# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::b2adfaec44e79e6e`
- routeId: `b2adfaec44e79e6e`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/skillExam/examiner/import`
- resolvedPath: `/admin/skillExam/examiner/import`
- controller: `AdminSkillExamController`
- handlerSignature: `com.shy.admin.controller.AdminSkillExamController#examinerImport(java.lang.Integer,java.lang.Long,org.springframework.web.multipart.MultipartFile)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminSkillExamController.java`
- handlerSummary: 导入考评员（Excel，按手机号匹配系统用户）
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | context | java.lang.Integer | False |  | tenant.shId |
| examId | queryOrForm | java.lang.Long | True |  |  |
| file | multipart | org.springframework.web.multipart.MultipartFile | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（7 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L628`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L629`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L633`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L628`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L629`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L633`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_activity, xhy_point_relation, xhy_sign_up_info, xhy_skill_exam, xhy_skill_examiner, zp_cert, zp_cert_page, zp_cert_page_content
- tablesWritten: xhy_skill_examiner

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_skill_exam | operation=skillExamMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L175 | via=dao-method-heuristic
- #2 | kind=read | sqlOp=SELECT | table=xhy_skill_examiner | operation=skillExaminerMapper.selectByExample(existExample) | branch=L671 if (!importUserIdByMobile.isEmpty()) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L597 | via=SelectByExampleMapper.selectByExample
- #3 | kind=write | sqlOp=DML | table=xhy_skill_examiner | operation=skillExaminerMapper.insertSelective(examiner) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L582 | via=InsertSelectiveMapper.insertSelective
- #4 | kind=read | sqlOp=SELECT | table=xhy_skill_examiner | operation=skillExaminerMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2706 | via=dao-method-heuristic
- #5 | kind=read | sqlOp=SELECT | table=xhy_sign_up_info | operation=signUpInfoMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L81 | via=dao-method-heuristic
- #6 | kind=read | sqlOp=SELECT | table=xhy_activity | operation=activityMapper.selectByPrimaryKey(activityId) | branch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType()) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #7 | kind=read | sqlOp=SELECT | table=xhy_point_relation | operation=pointRelationMapper.selectByExampleLimitOne(example) | branch=L90 if (type == SignUpTypeEnum.TRAINING.getType()) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L583 | via=dao-method-heuristic
- #8 | kind=read | sqlOp=SELECT | table=zp_cert | operation=certMapper.selectByPrimaryKey(certId) | branch=L102 if (signUpInfo.getCertId() != null) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L249 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #9 | kind=read | sqlOp=SELECT | table=zp_cert_page | operation=certPageMapper.selectByExample(example) | branch=L259 if (cert != null && Boolean.TRUE.equals(needContent)) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L335 | via=SelectByExampleMapper.selectByExample
- #10 | kind=read | sqlOp=SELECT | table=zp_cert_page_content | operation=certPageContentMapper.selectByExample(example) | branch=L336 if (withContent && pages != null && !pages.isEmpty()) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L354 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(examId == null,"请先保存批次信息！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L628
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(file == null || file.isEmpty(),"请上传文件！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L629
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(CollUtil.isEmpty(rows),"未解析到有效数据！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L633
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(exam == null,"未找到考试批次！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L176
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(signUpInfo == null,"未找到报名配置！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L178
- #6 | type=com.alibaba.excel.exception.ExcelAnalysisException | via=throw | status=200 | branch=L716 if (!listener.isOverLimit()) | snippet=e | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L717
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(listener.isOverLimit(),"单次导入数据建议不超过 " + EXAMINER_IMPORT_MAX_ROWS + " 条") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L721
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L82 if (signUpInfo == null) | snippet=new ValidateException("参数错误-223") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L83
- #9 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=38 | reason=LLM 源码切片仅保留前 24/38 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_skill_examiner ← operation=skillExaminerMapper.insertSelective(examiner) callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L582

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 6 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminSkillExamController sig=examinerImport(java.lang.Integer,java.lang.Long,org.springframework.web.multipart.MultipartFile) file=xhy-api/src/main/java/com/shy/admin/controller/AdminSkillExamController.java#L145-L151 incomingBranch=None
```java
 145:     @PostMapping("/examiner/import")
 146:     @Operation(summary = "导入考评员（Excel，按手机号匹配系统用户）")
 147:     public Object examinerImport(@RequestShId Integer shId,
 148:                                  @RequestParam Long examId,
 149:                                  @RequestPart("file") MultipartFile file) throws IOException {
 150:         return ResponseUtil.ok(skillExamService.importExaminers(shId, examId, file));
 151:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.SkillExamServiceImpl sig=importExaminers(java.lang.Integer,java.lang.Long,org.springframework.web.multipart.MultipartFile) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L623-L700 incomingBranch=None
```java
 623:     /**
 624:      * 导入考评员：Excel 解析、批量查用户/查已有考评员都在事务外，只有落库段开短事务
 625:      */
 626:     @Override
 627:     public Map<String, Object> importExaminers(Integer shId, Long examId, MultipartFile file) throws IOException {
 628:         AssertUtils.error(examId == null, "请先保存批次信息！");
 629:         AssertUtils.error(file == null || file.isEmpty(), "请上传文件！");
 630:         getExamDetail(examId, shId);
 631: 
 632:         List<SkillExamExaminerImportRow> rows = readExaminerImportRows(file);
 633:         AssertUtils.error(CollUtil.isEmpty(rows), "未解析到有效数据！");
 634: 
 635:         // 第一轮：空值、文件内手机号重复先判掉，其余按手机号收集待匹配
 636:         List<String> emptyNames = new ArrayList<>();
 637:         List<String> duplicateNames = new ArrayList<>();
 638:         List<String> notFoundNames = new ArrayList<>();
 639:         List<String> existsNames = new ArrayList<>();
 640:         Map<String, String> nameByMobile = new LinkedHashMap<>();
 641:         Set<String> seenMobiles = new HashSet<>();
 642:         for (SkillExamExaminerImportRow row : rows) {
 643:             String username = row == null ? null : StringUtils.trimToNull(row.getUsername());
 644:             String mobile = row == null ? null : StringUtils.trimToNull(row.getMobile());
 645:             if (username == null || mobile == null) {
 646:                 emptyNames.add(username != null ? username : (mobile != null ? mobile : "未填写姓名/手机号"));
 647:                 continue;
 648:             }
 649:             if (!seenMobiles.add(mobile)) {
 650:                 duplicateNames.add(username);
 651:                 continue;
 652:             }
 653:             nameByMobile.put(mobile, username);
 654:         }
 655: 
 656:         // 第二轮：一次批量按手机号查本协会用户（需求 F：不再校验专家库）
 657:         List<String> mobiles = new ArrayList<>(nameByMobile.keySet());
 658:         Map<String, XhyUser> mobileUserMap = CollUtil.isEmpty(mobiles)
 659:                 ? Collections.emptyMap() : userService.getByMobiles(shId, mobiles);
 660:         Map<String, Long> importUserIdByMobile = new LinkedHashMap<>();
 661:         for (Map.Entry<String, String> entry : nameByMobile.entrySet()) {
 662:             XhyUser user = mobileUserMap.get(entry.getKey());
 663:             if (user == null || !Objects.equals(user.getShId(), shId)) {
 664:                 notFoundNames.add(entry.getValue());
 665:                 continue;
 666:             }
 667:             importUserIdByMobile.put(entry.getKey(), user.getId());
 668:         }
 669: 
 670:         // 第三轮：一次批量查本批次已有考评员，已在名单的计入失败
 671:         if (!importUserIdByMobile.isEmpty()) {
 672:             Set<Long> existUserIds = selectExaminerUserIds(shId, examId,
 673:                     new ArrayList<>(importUserIdByMobile.values()));
 674:             Iterator<Map.Entry<String, Long>> iterator = importUserIdByMobile.entrySet().iterator();
 675:             while (iterator.hasNext()) {
 676:                 Map.Entry<String, Long> entry = iterator.next();
 677:                 if (existUserIds.contains(entry.getValue())) {
 678:                     existsNames.add(nameByMobile.get(entry.getKey()));
 679:                     iterator.remove();
 680:                 }
 681:             }
 682:         }
 683: 
 684:         // 落库是本方法唯一的写库段，单独开短事务（事务内不持任何 IO/外部调用）
 685:         Integer insertedCount = transactionTemplate.execute(status -> insertExaminers(shId, examId,
 686:                 new ArrayList<>(importUserIdByMobile.values()), nextExaminerSortOrder(shId)));
 687:         int successCount = insertedCount == null ? 0 : insertedCount;
 688: 
 689:         Map<String, Object> result = new HashMap<>(4);
 690:         result.put("successCount", successCount);
 691:         result.put("failCount", emptyNames.size() + duplicateNames.size()
 692:                 + notFoundNames.size() + existsNames.size());
 693:         List<String> failReasons = new ArrayList<>(4);
 694:         addExaminerFailReason(failReasons, emptyNames, "姓名或手机号为空");
 695:         addExaminerFailReason(failReasons, duplicateNames, "文件中手机号重复");
 696:         addExaminerFailReason(failReasons, notFoundNames, "不在系统中");
 697:         addExaminerFailReason(failReasons, existsNames, "已是该批次考评员");
 698:         result.put("failReasons", failReasons);
 699:         return result;
 700:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.SkillExamServiceImpl sig=getExamDetail(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L171-L181 incomingBranch=None
```java
 171:     @Override
 172:     public XhySkillExam getExamDetail(Long id, Integer shId) {
 173:         ZPExample example = new ZPExample(XhySkillExam.class);
 174:         example.and().andEqualTo("id", id).andEqualTo("shId", shId).andEqualTo("deleted", false);
 175:         XhySkillExam exam = skillExamMapper.selectByExampleLimitOne(example);
 176:         AssertUtils.error(exam == null, "未找到考试批次！");
 177:         XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(id, SignUpTypeEnum.SKILL_CERTIFICATION.getType());
 178:         AssertUtils.error(signUpInfo == null, "未找到报名配置！");
 179:         exam.setSignUpInfo(signUpInfo);
 180:         return exam;
 181:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.SkillExamServiceImpl sig=readExaminerImportRows(org.springframework.web.multipart.MultipartFile) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L702-L724 incomingBranch=None
```java
 702:     /**
 703:      * 解析考评员导入 Excel（一行表头：姓名、手机号）
 704:      * 行数在监听器里实时判断，超过上限立即中断解析，不等整个文件读完
 705:      */
 706:     private List<SkillExamExaminerImportRow> readExaminerImportRows(MultipartFile file) throws IOException {
 707:         SkillExamExaminerImportListener listener = new SkillExamExaminerImportListener(EXAMINER_IMPORT_MAX_ROWS);
 708:         ExcelReaderBuilder read = EasyExcel.read(file.getInputStream(), SkillExamExaminerImportRow.class, listener);
 709:         read.headRowNumber(1);
 710:         read.autoTrim(true);
 711:         read.autoCloseStream(true);
 712:         try {
 713:             read.sheet().doRead();
 714:         } catch (ExcelAnalysisException e) {
 715:             // 只有「行数超限的主动中断」才吞掉，其它解析异常照常抛出
 716:             if (!listener.isOverLimit()) {
 717:                 throw e;
 718:             }
 719:             log.info("考评员导入行数超过 {}，已提前结束解析", EXAMINER_IMPORT_MAX_ROWS);
 720:         }
 721:         AssertUtils.error(listener.isOverLimit(),
 722:                 "单次导入数据建议不超过 " + EXAMINER_IMPORT_MAX_ROWS + " 条");
 723:         return listener.getRows();
 724:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.UserServiceImpl sig=getByMobiles(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L133-L136 incomingBranch=None
```java
 133:     @Override
 134:     public Map<String, XhyUser> getByMobiles(Integer shId, List<String> mobiles) {
 135:         return userQueryService.getByMobiles(shId, mobiles);
 136:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.SkillExamServiceImpl sig=selectExaminerUserIds(java.lang.Integer,java.lang.Long,java.util.List) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L590-L601 incomingBranch=L671 if (!importUserIdByMobile.isEmpty())
```java
 590:     /**
 591:      * 该批次已存在的考评员 userId（仅查入参涉及的用户）
 592:      */
 593:     private Set<Long> selectExaminerUserIds(Integer shId, Long examId, List<Long> userIds) {
 594:         ZPExample existExample = new ZPExample(XhySkillExaminer.class);
 595:         existExample.and().andEqualTo("shId", shId).andEqualTo("examId", examId)
 596:                 .andEqualTo("deleted", false).andIn("userId", userIds);
 597:         return skillExaminerMapper.selectByExample(existExample).stream()
 598:                 .map(XhySkillExaminer::getUserId)
 599:                 .filter(Objects::nonNull)
 600:                 .collect(Collectors.toSet());
 601:     }
```

### [7] role=service depth=2 class=com.shy.db.service.impl.SkillExamServiceImpl sig=insertExaminers(java.lang.Integer,java.lang.Long,java.util.List,int) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L556-L588 incomingBranch=None
```java
 556:     /**
 557:      * 批量写考评员行：已在本批次的用户跳过，其余按 sortOrder 追加
 558:      *
 559:      * @return 实际写入条数
 560:      */
 561:     private int insertExaminers(Integer shId, Long examId, List<Long> userIds, int startSort) {
 562:         if (CollUtil.isEmpty(userIds)) {
 563:             return 0;
 564:         }
 565:         Set<Long> existUserIds = selectExaminerUserIds(shId, examId, userIds);
 566:         Date now = new Date();
 567:         int sort = startSort;
 568:         int inserted = 0;
 569:         for (Long userId : userIds) {
 570:             if (existUserIds.contains(userId)) {
 571:                 continue;
 572:             }
 573:             XhySkillExaminer examiner = new XhySkillExaminer();
 574:             examiner.setId(SequenceUtils.getLongSequence());
 575:             examiner.setShId(shId);
 576:             examiner.setExamId(examId);
 577:             examiner.setUserId(userId);
 578:             examiner.setSortOrder(sort++);
 579:             examiner.setDeleted(false);
 580:             examiner.setCreateTime(now);
 581:             examiner.setUpdateTime(now);
 582:             skillExaminerMapper.insertSelective(examiner);
 583:             // 同一次入参内去重后的列表不会重复，但仍加入集合，防止调用方传入重复项
 584:             existUserIds.add(userId);
 585:             inserted++;
 586:         }
 587:         return inserted;
 588:     }
```

### [8] role=service depth=2 class=com.shy.db.service.impl.SkillExamServiceImpl sig=nextExaminerSortOrder(java.lang.Integer) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2699-L2711 incomingBranch=None
```java
2699:     /**
2700:      * 新增考评员排序：取本商会未删除考评员的最大 sort_order + 1；无记录则从 1 起。
2701:      */
2702:     private int nextExaminerSortOrder(Integer shId) {
2703:         ZPExample example = new ZPExample(XhySkillExaminer.class);
2704:         example.and().andEqualTo("shId", shId).andEqualTo("deleted", false);
2705:         example.setOrderByClause("sort_order desc");
2706:         XhySkillExaminer maxExaminer = skillExaminerMapper.selectByExampleLimitOne(example);
2707:         if (maxExaminer == null || maxExaminer.getSortOrder() == null) {
2708:             return 1;
2709:         }
2710:         return maxExaminer.getSortOrder() + 1;
2711:     }
```

### [9] role=service depth=2 class=com.shy.db.service.impl.SkillExamServiceImpl sig=addExaminerFailReason(java.util.List,java.util.List,java.lang.String) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L726-L734 incomingBranch=None
```java
 726:     /**
 727:      * 按原因分组拼接失败提示：同一原因的姓名顿号连接
 728:      */
 729:     private void addExaminerFailReason(List<String> target, List<String> names, String reason) {
 730:         if (CollUtil.isEmpty(names)) {
 731:             return;
 732:         }
 733:         target.add(names.stream().filter(Objects::nonNull).distinct().collect(Collectors.joining("、")) + reason);
 734:     }
```

### [10] role=service depth=3 class=com.shy.db.service.impl.SignUpInfoServiceImpl sig=getSignUpInfoBySubjectIdAndType(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L73-L111 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [11] role=service depth=3 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getByMobiles(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L121-L125 incomingBranch=None
```java
 121:     @Override
 122:     public Map<String, XhyUser> getByMobiles(Integer shId, List<String> mobiles) {
 123:         return getListByMobiles(shId, mobiles).stream()
 124:                 .collect(Collectors.toMap(XhyUser::getMobile, e -> e, (a, b) -> a));
 125:     }
```

### [12] role=other depth=3 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=None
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

### [13] role=component depth=4 class=com.shy.db.spi.activity.ActivitySignUpReadSpiImpl sig=getSignUpInfo(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L35-L40 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
```java
  35:     @Override
  36:     public ActivitySignUpBo getSignUpInfo(Integer shId, Long activityId) {
  37:         // 与 ActivityService.getById 等价：同为 activityMapper.selectByPrimaryKey
  38:         XhyActivity activity = activityMapper.selectByPrimaryKey(activityId);
  39:         return toBo(activity);
  40:     }
```

### [14] role=other depth=4 class=com.shy.db.spi.activity.ActivitySignUpBo sig=getActivityType() file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L51-L53 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
```java
  51:     public Integer getActivityType() {
  52:         return activityType;
  53:     }
```

### [15] role=other depth=4 class=com.shy.db.spi.activity.ActivitySignUpBo sig=getAuditStatus() file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L55-L57 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
```java
  55:     public Integer getAuditStatus() {
  56:         return auditStatus;
  57:     }
```

### [16] role=service depth=4 class=com.shy.db.service.impl.UserPointServiceImpl sig=findBySubjectId(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L578-L584 incomingBranch=L90 if (type == SignUpTypeEnum.TRAINING.getType())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [17] role=service depth=4 class=com.shy.db.service.impl.CertServiceImpl sig=getCertById(java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L463-L466 incomingBranch=L102 if (signUpInfo.getCertId() != null)
```java
 463:     @Override
 464:     public ZpCert getCertById(Integer certId) {
 465:         return certTemplateService.getCertById(certId);
 466:     }
```

### [18] role=service depth=4 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getListByMobiles(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L127-L137 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=other depth=4 class=com.shy.common.util.SequenceUtils sig=getNowTime() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171 incomingBranch=None
```java
 169:     private static long getNowTime() {
 170:         return System.currentTimeMillis();
 171:     }
```

### [20] role=other depth=4 class=com.shy.common.util.SequenceUtils sig=getNextMill() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167 incomingBranch=L110 if (sequence == 0L)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=component depth=5 class=com.shy.db.spi.activity.ActivitySignUpReadSpiImpl sig=toBo(com.shy.db.entity.XhyActivity) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L94-L113 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=service depth=5 class=com.shy.db.service.impl.CertTemplateServiceImpl sig=getCertById(java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L242-L245 incomingBranch=L102 if (signUpInfo.getCertId() != null)
```java
 242:     @Override
 243:     public ZpCert getCertById(Integer certId) {
 244:         return getCertById(certId, false);
 245:     }
```

### [23] role=other depth=6 class=com.shy.db.spi.activity.ActivitySignUpBo sig=attendSubjectType(java.lang.Integer) file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L152-L155 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=other depth=6 class=com.shy.db.spi.activity.ActivitySignUpBo sig=activityEndTime(java.util.Date) file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L147-L150 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
