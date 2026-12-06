# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::0fce3cdee670bd5b`
- routeId: `0fce3cdee670bd5b`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/admin/classHour/excelExport`
- resolvedPath: `/admin/classHour/excelExport`
- controller: `AdminMemberClassHourController`
- handlerSignature: `com.shy.admin.controller.AdminMemberClassHourController#excelExport(java.lang.Integer,java.lang.String,com.shy.common.auth.entity.XhyPrincipal)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberClassHourController.java`
- handlerSummary: 导出学时明细
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.login-info] @LoginInfo 完整登录主体 XhyPrincipal 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L21`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/LoginInfoResolver.java#L30-L57`、`xhy-common/src/main/java/com/shy/common/annotation/LoginInfo.java#L14-L18`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| year | query | java.lang.Integer | False |  |  |
| username | query | java.lang.String | False |  |  |
| principal | context | com.shy.common.auth.entity.XhyPrincipal | False |  | auth.loginInfo |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 3 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（2 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L327`、`xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L114`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L327`、`xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L114`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_company, xhy_member, xhy_member_class_hour, xhy_member_offer, xhy_member_user, xhy_user, zp_chamber, zp_chamber_branch, zp_expert_info, zp_job
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_member_class_hour | operation=classHourMapper.sumClassHourByUser(shId,searchKeyword,classHourYear) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L325 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberClassHourMapper.xml#L204-244 | dynamicTags=bind/if
- #2 | kind=read | sqlOp=SELECT | table=xhy_user | operation=classHourMapper.sumClassHourByUser(shId,searchKeyword,classHourYear) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L325 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberClassHourMapper.xml#L204-244 | dynamicTags=bind/if
- #3 | kind=read | sqlOp=SELECT | table=xhy_member | operation=classHourMapper.sumClassHourByUser(shId,searchKeyword,classHourYear) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L325 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberClassHourMapper.xml#L204-244 | dynamicTags=bind/if
- #4 | kind=read | sqlOp=SELECT | table=xhy_company | operation=classHourMapper.sumClassHourByUser(shId,searchKeyword,classHourYear) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L325 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberClassHourMapper.xml#L204-244 | dynamicTags=bind/if
- #5 | kind=read | sqlOp=SELECT | table=zp_expert_info | operation=expertInfoMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertQueryServiceImpl.java#L32 | via=SelectByExampleMapper.selectByExample
- #6 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1242 | via=SelectByExampleMapper.selectByExample
- #7 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L76 | via=SelectByExampleMapper.selectByExample
- #8 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L138 | via=SelectByExampleMapper.selectByExample
- #9 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L51 | via=SelectByExampleMapper.selectByExample
- #10 | kind=read | sqlOp=SELECT | table=zp_chamber | operation=chamberMapper.selectByPrimaryKey(shId) | branch=L357 if (needChamberName) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L358 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #11 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332 | via=SelectByExampleMapper.selectByExample
- #12 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848 | via=SelectByExampleMapper.selectByExample
- #13 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L169 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L326 if (rows.isEmpty()) | snippet=new ValidateException("暂无数据！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L327
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L113 if (needHead && headers == null && clazz == null) | snippet=new ValidateException("excel表头数据不能为空！") | ev=xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L114

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=41 | reason=LLM 源码切片仅保留前 24/41 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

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
- 0, 426, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminMemberClassHourController sig=excelExport(java.lang.Integer,java.lang.String,com.shy.common.auth.entity.XhyPrincipal) file=xhy-api/src/main/java/com/shy/admin/controller/AdminMemberClassHourController.java#L108-L114 incomingBranch=None
```java
 108:     @GetMapping("/excelExport")
 109:     @Operation(summary = "导出学时明细")
 110:     public Object excelExport(Integer year, String username,
 111:                               @LoginInfo XhyPrincipal principal) {
 112:         String path = memberClassHourService.excelExport(principal.getShId(), year, username);
 113:         return ResponseUtil.ok(path);
 114:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.MemberClassHourServiceImpl sig=excelExport(java.lang.Integer,java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L321-L348 incomingBranch=None
```java
 321:     @Override
 322:     public String excelExport(Integer shId, Integer classHourYear, String keyword) {
 323:         String searchKeyword = StrUtil.isBlank(keyword) ? null : keyword.trim();
 324:         // 按「用户」汇总全部未删除流水：与学员列表「累计学时」同一口径，一人一行，不再按会员身份拆行
 325:         List<ClassHourUserSumVo> rows = classHourMapper.sumClassHourByUser(shId, searchKeyword, classHourYear);
 326:         if (rows.isEmpty()) {
 327:             throw new ValidateException("暂无数据！");
 328:         }
 329:         // 身份仍要展示，但同一人的多个身份合并进一格，不再为每个身份各出一行
 330:         Map<Long, String> identityMap = buildUserIdentityTexts(shId,
 331:                 rows.stream().map(ClassHourUserSumVo::getUserId).collect(Collectors.toList()));
 332: 
 333:         List<ClassHourExportVo> exportList = new ArrayList<>(rows.size());
 334:         for (ClassHourUserSumVo row : rows) {
 335:             ClassHourExportVo vo = new ClassHourExportVo();
 336:             vo.setUsername(row.getUsername());
 337:             // 没有任何身份时显示「用户」，与学员列表的空身份兜底一致
 338:             vo.setIdentity(identityMap.getOrDefault(row.getUserId(), "用户"));
 339:             vo.setMobile(row.getMobile());
 340:             vo.setCompanyName(row.getCompanyName());
 341:             vo.setCompanyJob(row.getCompanyJob());
 342:             vo.setClassHours(row.getClassHours());
 343:             exportList.add(vo);
 344:         }
 345: 
 346:         byte[] bytes = ExcelUtils.writeExcel(exportList, "学时统计", null, ClassHourExportVo.class);
 347:         return cosClientUtils.uploadFile(bytes, shId, "学时统计", CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
 348:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.MemberClassHourServiceImpl sig=buildUserIdentityTexts(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L350-L397 incomingBranch=None
```java
 350:     /**
 351:      * 组装导出用的「身份」文本：复用学员列表的身份装配实现，把同一人的多个身份用「、」合成一格。
 352:      * 按批查询/装配，避免一次 IN 上千个用户。
 353:      */
 354:     private Map<Long, String> buildUserIdentityTexts(Integer shId, List<Long> userIds) {
 355:         if (CollUtil.isEmpty(userIds)) {
 356:             return Collections.emptyMap();
 357:         }
 358:         // 先按批取用户基础信息（companyId/companyName 都是用户表列），只用于装配身份，
 359:         // 导出行的姓名/手机号/单位/职务已由取数 SQL 一并带出，这里不再重复取会员信息
 360:         List<UserManageVo> personRows = BatchExecutor.batch(userIds, batch -> {
 361:             Map<Long, XhyUser> userMap = memberUserService.getByIds(batch);
 362:             // 专家身份与学员列表同源：漏了这一步，纯专家用户会显示成「用户」
 363:             Map<Long, ZpExpertInfo> expertMap = expertQueryService.getExpertMapByUserIds(batch);
 364:             List<UserManageVo> rows = new ArrayList<>(userMap.size());
 365:             userMap.forEach((userId, user) -> {
 366:                 if (user == null) {
 367:                     // 用户已被删除时不补身份，导出仍保留流水合计，身份显示「用户」
 368:                     return;
 369:                 }
 370:                 UserManageVo row = new UserManageVo();
 371:                 row.setShId(shId);
 372:                 row.setUserId(userId);
 373:                 row.setCompanyId(user.getCompanyId());
 374:                 row.setCompanyName(user.getCompanyName());
 375:                 ZpExpertInfo expert = expertMap.get(userId);
 376:                 row.setExpertId(expert == null ? null : expert.getId());
 377:                 rows.add(row);
 378:             });
 379:             return rows;
 380:         });
 381:         // 与学员列表同一套身份装配（会员/任职/单位），保证两边「身份」列的展示口径一致；
 382:         // 借用分批能力控制 IN 规模，装配结果写回 batch 内的行，返回值不使用
 383:         BatchExecutor.batch(personRows, batch -> {
 384:             memberUserService.buildPersonalIdentity(batch, shId, true);
 385:             return Collections.<UserManageVo>emptyList();
 386:         });
 387:         Map<Long, String> result = new HashMap<>(personRows.size());
 388:         for (UserManageVo row : personRows) {
 389:             String text = row.getIdentityList() == null ? null : row.getIdentityList().stream()
 390:                     .map(UserIdentityDto::getIdentity)
 391:                     .filter(StrUtil::isNotBlank)
 392:                     .distinct()
 393:                     .collect(Collectors.joining("、"));
 394:             result.put(row.getUserId(), StrUtil.isBlank(text) ? "用户" : text);
 395:         }
 396:         return result;
 397:     }
```

### [4] role=other depth=2 class=com.shy.common.export.excel.ExcelUtils sig=writeExcel(java.util.List,java.lang.String,java.util.List,java.lang.Class,com.alibaba.excel.write.handler.WriteHandler[]) file=xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L96-L98 incomingBranch=None
```java
  96:     public static byte[] writeExcel(List<?> data, String sheetName, List<List<String>> headers, Class<?> clazz, WriteHandler... handlers) {
  97:         return writeExcel(data, sheetName, headers, clazz, true, handlers);
  98:     }
```

### [5] role=component depth=2 class=com.shy.common.util.COSClientUtils sig=uploadFile(byte[],java.lang.Integer,java.lang.String,com.shy.common.enums.CosFilePathEnum,com.shy.common.enums.FileSuffixEnum) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1145-L1156 incomingBranch=None
```java
1145:     /**
1146:      * 上传带标题的文件
1147:      * @param bytes 字节数组
1148:      * @param title 文件标题
1149:      * @param filePath 文件夹路径
1150:      * @param suffix 文件后缀
1151:      * @return cos地址
1152:      */
1153:     public String uploadFile(byte[] bytes, Integer shId, String title, CosFilePathEnum filePath, FileSuffixEnum suffix) {
1154:         String fullName = "shy/" + shId + filePath.getPath() + title + "-" + System.currentTimeMillis() + "." + suffix.getSuffix();
1155:         return uploadFile(bytes, fullName);
1156:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.MemberUserServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L144-L147 incomingBranch=None
```java
 144:     @Override
 145:     public Map<Long, XhyUser> getByIds(List<Long> userIds) {
 146:         return userQueryService.getByIds(userIds);
 147:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.ExpertQueryServiceImpl sig=getExpertMapByUserIds(java.util.List) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertQueryServiceImpl.java#L25-L34 incomingBranch=None
```java
  25:     @Override
  26:     public Map<Long, ZpExpertInfo> getExpertMapByUserIds(List<Long> userIds) {
  27:         if (CollUtil.isEmpty(userIds)) {
  28:             return new HashMap<>(0);
  29:         }
  30:         ZPExample example = new ZPExample(ZpExpertInfo.class);
  31:         example.or().andIn("userId", userIds).andEqualTo("deleted", 0).andEqualTo("status", EXPERT_STATUS_NORMAL);
  32:         return expertInfoMapper.selectByExample(example).stream()
  33:                 .collect(Collectors.toMap(ZpExpertInfo::getUserId, e -> e, (a, b) -> a));
  34:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.MemberUserServiceImpl sig=buildPersonalIdentity(java.util.List,java.lang.Integer,boolean) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L886-L954 incomingBranch=None
```java
 886:     @Override
 887:     public void buildPersonalIdentity(List<UserManageVo> personList, Integer shId, boolean needOfferInfo) {
 888:         List<Long> userIds = personList.stream().map(UserManageVo::getUserId).filter(e -> e != null && e > 0).collect(Collectors.toList());
 889:         List<Long> companyIds = personList.stream().map(UserManageVo::getCompanyId).filter(e -> e != null && e > 0).collect(Collectors.toList());
 890:         //查找个人会员信息
 891:         Map<Long, List<XhyMemberUser>> memberUserMap = getMemberUserMapByUserIds(userIds);
 892:         List<Long> memberIds = memberUserMap.values().stream().flatMap(e -> e.stream().map(XhyMemberUser::getMemberId))
 893:                 .distinct().collect(Collectors.toList());
 894: 
 895:         //会员信息
 896:         List<XhyMember> memberList = memberQueryService.getByIds(memberIds);
 897:         Map<Long, XhyMember> memberMap = memberList.stream().collect(Collectors.toMap(XhyMember::getId, e -> e, (a, b) -> a));
 898:         //任职信息
 899:         List<XhyMemberOffer> memberOffers = needOfferInfo ? memberOfferQueryService.getByUserIds(userIds) : new ArrayList<>();
 900:         Map<Long, List<XhyMemberOffer>> offerMap = memberOffers.stream().collect(Collectors.groupingBy(XhyMemberOffer::getUserId));
 901:         //查找单位会员信息
 902:         Map<Long, List<XhyMember>> companyMemberMap = memberQueryService.getByCompanyIds(shId, companyIds);
 903:         memberList.addAll(companyMemberMap.values().stream().flatMap(Collection::stream).collect(Collectors.toList()));
 904: 
 905:         List<Long> memberCompanyIds = memberList.stream().map(XhyMember::getCompanyId).filter(e -> e != null && e > 0).distinct().collect(Collectors.toList());
 906:         companyIds.addAll(memberCompanyIds);
 907:         Map<Long, XhyCompany> companyMap = companyQueryService.getByIds(companyIds);
 908: 
 909:         //查找协会信息 Map<branchId, 分支名称>
 910:         Map<Integer, String> branchNameMap = memberBranchQueryService.getBranchMap(shId, true);
 911: 
 912:         //构造用户身份信息
 913:         for (UserManageVo userManageVo : personList) {
 914:             Long id = userManageVo.getUserId();
 915:             List<XhyMemberUser> userMembers = memberUserMap.getOrDefault(id, new ArrayList<>(0));
 916:             List<XhyMemberOffer> offers = offerMap.getOrDefault(id, new ArrayList<>(0));
 917:             //填充会员身份
 918:             List<String> memberCompanyNames = new ArrayList<>();
 919:             userMembers.forEach(e -> {
 920:                 XhyMember member = memberMap.get(e.getMemberId());
 921:                 if (member != null) {
 922:                     //获取协会分支名称
 923:                     String branchName = branchNameMap.get(member.getBranchId());
 924:                     //会员身份
 925:                     dealUserMemberData(userManageVo, companyMap, memberCompanyNames, e, member, branchName);
 926:                 }
 927:             });
 928:             //填充任职身份
 929:             offers.forEach(e -> {
 930:                 //获取协会分支名称
 931:                 String branchName = branchNameMap.get(e.getBranchId());
 932:                 String jobName = e.getJobName();
 933:                 if (StringUtils.isBlank(jobName)) {
 934:                     log.error("用户id:{}，会员id:{}，会员职位名称为空", userManageVo.getUserId(), e.getId());
 935:                 } else {
 936:                     //构造身份dto
 937:                     UserIdentityDto userIdentityDto = new UserIdentityDto();
 938:                     userIdentityDto.setBranchName(branchName);
 939:                     userIdentityDto.setBranchId(e.getBranchId());
 940:                     userIdentityDto.setIdentityType(1);
 941:                     userIdentityDto.setIdentity(branchName + jobName);
 942:                     userIdentityDto.setIsOffer(true);
 943:                     userIdentityDto.setSubjectId(e.getId());
 944:                     userManageVo.getIdentityList().add(userIdentityDto);
 945:                 }
 946:             });
 947:             //填充非会员身份
 948:             dealNoMemberData(companyMemberMap, userManageVo, companyMap, memberCompanyNames);
 949:             // 如果一个身份都没有，加一个用户身份
 950:             if (userManageVo.getIdentityList().isEmpty()) {
 951:                 addUserIdentity(userManageVo.getIdentityList(), null, 3, "用户");
 952:             }
 953:         }
 954:     }
```

### [9] role=other depth=3 class=com.shy.common.export.excel.ExcelUtils sig=writeExcel(java.util.List,java.lang.String,java.util.List,java.lang.Class,boolean,com.alibaba.excel.write.handler.WriteHandler[]) file=xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L100-L102 incomingBranch=None
```java
 100:     public static byte[] writeExcel(List<?> data, String sheetName, List<List<String>> headers, Class<?> clazz, boolean needHead, WriteHandler... handlers) {
 101:         return writeExcel(data, sheetName, headers, clazz, needHead, null, handlers);
 102:     }
```

### [10] role=component depth=3 class=com.shy.common.util.COSClientUtils sig=uploadFile(byte[],java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L273-L296 incomingBranch=None
```java
 273:     public String uploadFile(byte[] bytes, String fileName) {
 274:         fileName = CommonUtil.disposeFileName(fileName);
 275:         String backUrl = "";
 276: 
 277:         ObjectMetadata metadata = new ObjectMetadata();
 278: 
 279:         metadata.setContentLength(bytes.length);
 280:         if (fileName.contains("nginx-sync/")) {
 281:             metadata.setCacheControl("no-cache, no-store, must-revalidate");
 282:         }
 283:         PutObjectRequest putObjectRequest = new PutObjectRequest(config.getCosBucket(), fileName,
 284:                 new ByteArrayInputStream(bytes), metadata);
 285: 
 286:         COSClient cc = getCosClient();
 287:         try {
 288:             cc.putObject(putObjectRequest);
 289:             // putObjectResult会返回文件的etag
 290:             return genKey(fileName, 1);
 291:         } catch (CosClientException e) {
 292:             logger.error("", e);
 293:         }
 294: 
 295:         return backUrl;
 296:     }
```

### [11] role=service depth=4 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L57-L69 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [12] role=service depth=4 class=com.shy.db.service.impl.MemberUserServiceImpl sig=getMemberUserMapByUserIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1236-L1253 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [13] role=service depth=4 class=com.shy.db.service.impl.MemberQueryServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L49-L58 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [14] role=service depth=4 class=com.shy.db.service.impl.MemberOfferQueryServiceImpl sig=getByUserIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferQueryServiceImpl.java#L35-L40 incomingBranch=None
```java
  35:     @Override
  36:     public List<XhyMemberOffer> getByUserIds(List<Long> userIds) {
  37:         List<XhyMemberOffer> memberOffers = memberOfferQuerySupport.getByUserIds(userIds);
  38:         memberOfferJobNameSupport.fillJobName(memberOffers);
  39:         return memberOffers;
  40:     }
```

### [15] role=service depth=4 class=com.shy.db.service.impl.MemberQueryServiceImpl sig=getByCompanyIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L67-L78 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [16] role=service depth=4 class=com.shy.db.service.CompanyQueryService sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/CompanyQueryService.java#L28-L28 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [17] role=service depth=4 class=com.shy.db.service.impl.MemberBranchQueryServiceImpl sig=getBranchMap(java.lang.Integer,boolean) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberBranchQueryServiceImpl.java#L16-L19 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=4 class=com.shy.db.service.impl.MemberUserServiceImpl sig=dealUserMemberData(com.shy.db.vo.UserManageVo,java.util.Map,java.util.List,com.shy.db.entity.XhyMemberUser,com.shy.db.entity.XhyMember,java.lang.String) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1165-L1200 incomingBranch=L921 if (member != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=service depth=4 class=com.shy.db.service.impl.MemberUserServiceImpl sig=dealNoMemberData(java.util.Map,com.shy.db.vo.UserManageVo,java.util.Map,java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1211-L1233 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=4 class=com.shy.db.service.impl.MemberUserServiceImpl sig=addUserIdentity(java.util.List,java.lang.Long,java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1202-L1209 incomingBranch=L950 if (userManageVo.getIdentityList().isEmpty())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=other depth=4 class=com.shy.common.export.excel.ExcelUtils sig=writeExcel(java.util.List,java.lang.String,java.util.List,java.lang.Class,boolean,java.util.List,com.alibaba.excel.write.handler.WriteHandler[]) file=xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L111-L148 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=component depth=4 class=com.shy.common.util.COSClientUtils sig=getCosClient() file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L142-L144 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=component depth=4 class=com.shy.common.util.COSClientUtils sig=genKey(java.lang.String,int) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L330-L333 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=5 class=com.shy.db.service.impl.MemberQueryServiceImpl sig=getByUserIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L134-L139 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
