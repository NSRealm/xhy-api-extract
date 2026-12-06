# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::e4d1c59ffab5de1f`
- routeId: `e4d1c59ffab5de1f`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/admin/memberShip/exportExpiredListNew`
- resolvedPath: `/admin/memberShip/exportExpiredListNew`
- controller: `AdminMemberShipController`
- handlerSignature: `com.shy.admin.controller.AdminMemberShipController#exportExpiredListNew(java.lang.Integer,java.lang.Integer,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberShipController.java`
- handlerSummary: 导出未缴费会员信息
- handlerDoc: 导出未缴费会员信息
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [param.request-user] @RequestUser 当前登录用户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L20`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestUserResolver.java#L31-L70`、`xhy-common/src/main/java/com/shy/common/annotation/RequestUser.java#L14-L23`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | context | java.lang.Integer | False |  | tenant.shId |
| branchId | query | java.lang.Integer | False | 0 |  |
| userId | context | java.lang.Long | False |  | auth.user |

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
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L449`、`xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L114`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L449`、`xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L114`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_admin, xhy_company, xhy_member, xhy_member_user, xhy_user, zp_chamber_branch, zp_job
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null) | branch=L869 if (userType == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L870 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375 | dynamicTags=foreach/if
- #2 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null) | branch=L869 if (userType == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L870 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375 | dynamicTags=foreach/if
- #3 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null) | branch=L869 if (userType == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L871 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387 | dynamicTags=foreach/if
- #4 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null) | branch=L869 if (userType == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L871 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387 | dynamicTags=foreach/if
- #5 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null) | branch=L875 if (userType == 1) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L876 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387 | dynamicTags=foreach/if
- #6 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null) | branch=L875 if (userType == 1) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L876 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387 | dynamicTags=foreach/if
- #7 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L878 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375 | dynamicTags=foreach/if
- #8 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L878 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375 | dynamicTags=foreach/if
- #9 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.getExpiredMembers(shId,branchId,expireTime,keyword,expired,adminId,sort,regionCode,jobId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L316 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L687-750 | dynamicTags=if
- #10 | kind=read | sqlOp=SELECT | table=xhy_company | operation=memberMapper.getExpiredMembers(shId,branchId,expireTime,keyword,expired,adminId,sort,regionCode,jobId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L316 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L687-750 | dynamicTags=if
- #11 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberMapper.getExpiredMembers(shId,branchId,expireTime,keyword,expired,adminId,sort,regionCode,jobId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L316 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L687-750 | dynamicTags=if
- #12 | kind=read | sqlOp=SELECT | table=zp_job | operation=memberMapper.getExpiredMembers(shId,branchId,expireTime,keyword,expired,adminId,sort,regionCode,jobId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L316 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L687-750 | dynamicTags=if
- #13 | kind=read | sqlOp=SELECT | table=xhy_admin | operation=adminMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L70 | via=dao-method-heuristic
- #14 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByPrimaryKey(branchId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L657 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #15 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L448 if (memberExpireInfos == null || memberExpireInfos.isEmpty()) | snippet=new ValidateException("暂无过期未缴费会员！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L449
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L113 if (needHead && headers == null && clazz == null) | snippet=new ValidateException("excel表头数据不能为空！") | ev=xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L114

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
- 本接口共 6 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminMemberShipController sig=exportExpiredListNew(java.lang.Integer,java.lang.Integer,java.lang.Long) file=xhy-api/src/main/java/com/shy/admin/controller/AdminMemberShipController.java#L81-L89 incomingBranch=None
```java
  81:     /**
  82:      * 导出未缴费会员信息
  83:      */
  84:     @GetMapping("/exportExpiredListNew")
  85:     @Operation(summary = "导出未缴费会员信息")
  86:     public Object exportExpiredListNew(@RequestShId Integer shId, @RequestParam(defaultValue = "0") Integer branchId,@RequestUser Long userId) {
  87:         String path = membershipPaymentService.exportExpiredListNew(shId, branchId, userId);
  88:         return ResponseUtil.ok(path);
  89:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.MembershipPaymentServiceImpl sig=exportExpiredListNew(java.lang.Integer,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L443-L477 incomingBranch=None
```java
 443:     @Override
 444:     public String exportExpiredListNew(Integer shId, Integer branchId, Long userId) {
 445:         String regionCode = adminService.getAdminRegion(shId, userId);
 446:         List<MemberExpireInfo> memberExpireInfos = memberService.getExpiredMembers(shId, branchId, "jobDesc", regionCode);
 447: 
 448:         if (memberExpireInfos == null || memberExpireInfos.isEmpty()) {
 449:             throw new ValidateException("暂无过期未缴费会员！");
 450:         }
 451:         //获取联系人信息
 452:         List<Long> memberIds = memberExpireInfos.stream().map(MemberExpireInfo::getMemberId).collect(Collectors.toList());
 453:         List<XhyUser> memberUsers = memberUserService.getByMemberIds(memberIds, 3);
 454:         Map<Long, List<XhyUser>> userMap = new HashMap<>();
 455:         if (memberUsers != null && !memberUsers.isEmpty()) {
 456:             userMap = memberUsers.stream().collect(Collectors.groupingBy(XhyUser::getMemberId));
 457:         }
 458:         List<ExpiredMemberExportBo> exportBoList = new ArrayList<>();
 459:         for (MemberExpireInfo item : memberExpireInfos) {
 460:             //如果customFee有值，则会费标准以customFee为准
 461:             if (item.getCustomFee() != null && item.getCustomFee().compareTo(BigDecimal.valueOf(-1)) > 0) {
 462:                 item.setMembershipFees(item.getCustomFee());
 463:             }
 464:             ExpiredMemberExportBo bo = new ExpiredMemberExportBo();
 465:             BeanUtils.copyProperties(item, bo);
 466:             bo.setPayedTo(DateUtil.format(item.getPayedTo(), "yyyy-MM-dd"));
 467: 
 468:             if (!userMap.isEmpty() && userMap.containsKey(item.getMemberId())) {
 469:                 bo.setContactName(userMap.get(item.getMemberId()).get(0).getUsername());
 470:                 bo.setContactMobile(userMap.get(item.getMemberId()).get(0).getMobile());
 471:             }
 472:             exportBoList.add(bo);
 473:         }
 474: 
 475:         byte[] bytes = ExcelUtils.writeExcel(exportBoList, "未缴费会员信息", null, ExpiredMemberExportBo.class);
 476:         return cosClientUtils.uploadFile(bytes, shId, CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
 477:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.AdminServiceImpl sig=getAdminRegion(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L237-L240 incomingBranch=None
```java
 237:     @Override
 238:     public String getAdminRegion(Integer shId, Long userId) {
 239:         return getAdminRegion(shId, userId, null);
 240:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.MemberServiceImpl sig=getExpiredMembers(java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.String) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L266-L269 incomingBranch=None
```java
 266:     @Override
 267:     public List<MemberExpireInfo> getExpiredMembers(Integer shId, Integer branchId, String jobDesc, String regionCode) {
 268:         return memberQueryService.getExpiredMembers(shId, branchId, new Date(), null, true, null, jobDesc, regionCode, null);
 269:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.MemberUserServiceImpl sig=getByMemberIds(java.util.List,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L863-L879 incomingBranch=None
```java
 863:     @Override
 864:     public List<XhyUser> getByMemberIds(List<Long> memberIds, Integer userType) {
 865:         if (memberIds.isEmpty()) {
 866:             return new ArrayList<>();
 867:         }
 868: 
 869:         if (userType == null) {
 870:             List<XhyUser> contactUsers = memberUserMapper.getContactUsersByMemberIds(memberIds, null, null, null, null);
 871:             List<XhyUser> delegateUser = memberUserMapper.getDelegateUserByMemberIds(memberIds, null, 1, null, null, null);
 872:             contactUsers.addAll(delegateUser);
 873:             return contactUsers.stream().sorted(Comparator.comparingInt(XhyUser::getUserType)).collect(Collectors.toList());
 874:         }
 875:         if (userType == 1) {
 876:             return memberUserMapper.getDelegateUserByMemberIds(memberIds, null, 1, null, null, null);
 877:         }
 878:         return memberUserMapper.getContactUsersByMemberIds(memberIds, null, null, null, null);
 879:     }
```

### [6] role=other depth=2 class=com.shy.common.export.excel.ExcelUtils sig=writeExcel(java.util.List,java.lang.String,java.util.List,java.lang.Class,com.alibaba.excel.write.handler.WriteHandler[]) file=xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L96-L98 incomingBranch=None
```java
  96:     public static byte[] writeExcel(List<?> data, String sheetName, List<List<String>> headers, Class<?> clazz, WriteHandler... handlers) {
  97:         return writeExcel(data, sheetName, headers, clazz, true, handlers);
  98:     }
```

### [7] role=component depth=2 class=com.shy.common.util.COSClientUtils sig=uploadFile(byte[],java.lang.Integer,com.shy.common.enums.CosFilePathEnum,com.shy.common.enums.FileSuffixEnum) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1112-L1121 incomingBranch=None
```java
1112:     /**
1113:      * 上传文件，后缀为枚举
1114:      * @param bytes 字节数组
1115:      * @param filePath 文件夹路径
1116:      * @return cos地址
1117:      */
1118:     public String uploadFile(byte[] bytes, Integer shId, CosFilePathEnum filePath, FileSuffixEnum suffix) {
1119:         String fileName = "shy/" + shId + filePath.getPath() + UUIDGen.getUUID() + "." + suffix.getSuffix();
1120:         return uploadFile(bytes, fileName);
1121:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.AdminServiceImpl sig=getAdminRegion(java.lang.Integer,java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L242-L251 incomingBranch=None
```java
 242:     @Override
 243:     public String getAdminRegion(Integer shId, Long userId, Integer currentAdminBranch) {
 244:         XhyAdmin admin = getByUserId(userId);
 245:         int adminRegion = admin != null && admin.getAdminRegion() != null ? admin.getAdminRegion() : 0;
 246:         int adminBranch = currentAdminBranch == null ? admin != null && admin.getAdminBranch() != null ? admin.getAdminBranch() : 0 : currentAdminBranch;
 247:         if (adminRegion > 0) {
 248:             return RegionCache.getDistrictsByCodeLike(adminRegion);
 249:         }
 250:         return chamberBranchReadSpi.getServiceRegionCodeIfServiceCentre(adminBranch);
 251:     }
```

### [9] role=service depth=3 class=com.shy.db.service.impl.MemberQueryServiceImpl sig=getExpiredMembers(java.lang.Integer,java.lang.Integer,java.util.Date,java.lang.String,java.lang.Boolean,java.lang.Long,java.lang.String,java.lang.String,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L312-L317 incomingBranch=None
```java
 312:     @Override
 313:     public List<MemberExpireInfo> getExpiredMembers(Integer shId, Integer branchId, Date expireTime, String keyword,
 314:                                                     Boolean expired, Long adminId, String sort, String regionCode,
 315:                                                     Integer jobId) {
 316:         return memberMapper.getExpiredMembers(shId, branchId, expireTime, keyword, expired, adminId, sort, regionCode, jobId);
 317:     }
```

### [10] role=other depth=3 class=com.shy.common.export.excel.ExcelUtils sig=writeExcel(java.util.List,java.lang.String,java.util.List,java.lang.Class,boolean,com.alibaba.excel.write.handler.WriteHandler[]) file=xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L100-L102 incomingBranch=None
```java
 100:     public static byte[] writeExcel(List<?> data, String sheetName, List<List<String>> headers, Class<?> clazz, boolean needHead, WriteHandler... handlers) {
 101:         return writeExcel(data, sheetName, headers, clazz, needHead, null, handlers);
 102:     }
```

### [11] role=other depth=3 class=com.shy.common.util.UUIDGen sig=getUUID() file=xhy-common/src/main/java/com/shy/common/util/UUIDGen.java#L16-L18 incomingBranch=None
```java
  16:     public static String getUUID() {
  17:         return UUID.randomUUID().toString().replaceAll("-", "");
  18:     }
```

### [12] role=component depth=3 class=com.shy.common.util.COSClientUtils sig=uploadFile(byte[],java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L273-L296 incomingBranch=None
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

### [13] role=service depth=4 class=com.shy.db.service.impl.AdminServiceImpl sig=getByUserId(java.lang.Long) file=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L64-L76 incomingBranch=None
```java
  64:     @Override
  65:     public XhyAdmin getByUserId(Long userId) {
  66:         ZPExample example = new ZPExample(XhyAdmin.class);
  67:         example.and().andEqualTo("userId", userId)
  68:                 .andEqualTo("deleted", false);
  69:         example.setOrderByClause("sh_id asc, id asc");
  70:         XhyAdmin admin = adminMapper.selectByExampleLimitOne(example);
  71:         if (admin == null) {
  72:             return null;
  73:         }
  74:         applyUserInfo(admin, userService.getById(admin.getUserId()));
  75:         return admin;
  76:     }
```

### [14] role=other depth=4 class=com.shy.common.util.RegionCache sig=getDistrictsByCodeLike(java.lang.Integer) file=xhy-common/src/main/java/com/shy/common/util/RegionCache.java#L129-L142 incomingBranch=L247 if (adminRegion > 0)
```java
 129:     public static String getDistrictsByCodeLike(Integer code) {
 130:         if (code == null || code == 0) {
 131:             return null;
 132:         }
 133:         String regionCode;
 134:         if (code % 10000 == 0) {
 135:             regionCode = code / 10000 + "%";
 136:         } else if (code % 100 == 0) {
 137:             regionCode = code / 100 + "%";
 138:         } else {
 139:             regionCode = code.toString();
 140:         }
 141:         return regionCode;
 142:     }
```

### [15] role=service depth=4 class=com.shy.db.member.spi.ChamberBranchReadSpiImpl sig=getServiceRegionCodeIfServiceCentre(java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/ChamberBranchReadSpiImpl.java#L33-L36 incomingBranch=None
```java
  33:     @Override
  34:     public String getServiceRegionCodeIfServiceCentre(Integer branchId) {
  35:         return chamberBranchService.getServiceRegionCodeIfServiceCentre(branchId);
  36:     }
```

### [16] role=other depth=4 class=com.shy.common.export.excel.ExcelUtils sig=writeExcel(java.util.List,java.lang.String,java.util.List,java.lang.Class,boolean,java.util.List,com.alibaba.excel.write.handler.WriteHandler[]) file=xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L111-L148 incomingBranch=None
```java
 111:     private static byte[] writeExcel(List<?> data, String sheetName, List<List<String>> headers, Class<?> clazz, boolean needHead, List<String> includeFields, WriteHandler... handlers) {
 112:         log.info("========导出excel：" + sheetName);
 113:         if (needHead && headers == null && clazz == null) {
 114:             throw new ValidateException("excel表头数据不能为空！");
 115:         }
 116:         data = truncateExcelRows(data);
 117:         try (ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
 118:             ExcelWriterBuilder builder = EasyExcel.write(bos);
 119:             if (needHead) {
 120:                 if (clazz != null) {
 121:                     builder.head(clazz);
 122:                 } else {
 123:                     builder.head(headers);
 124:                 }
 125:             }
 126:             if (includeFields != null && !includeFields.isEmpty()) {
 127:                 builder.includeColumnFieldNames(includeFields).orderByIncludeColumn(true);
 128:             }
 129: 
 130:             builder.registerWriteHandler(ExcelUtils.cellStyle())
 131:                     .registerWriteHandler(ExcelUtils.customerStyle())
 132:                     .registerWriteHandler(new CustomCellWriteWidthStyleStrategy())
 133:                     .registerWriteHandler(new CustomCellWriteHeightStyleStrategy())
 134:                     .registerWriteHandler(getLongTextCellWriteHandler()); // 处理超长文本
 135: 
 136:             for (WriteHandler handler : handlers) {
 137:                 builder.registerWriteHandler(handler);
 138:             }
 139: 
 140:             sheetName = sheetName.replaceAll("[*/:\\\\\\[\\]?]", "-");
 141:             WriteSheet sheet = EasyExcel.writerSheet(sheetName).needHead(needHead).build();
 142:             builder.build().write(data, sheet).finish();
 143:             return bos.toByteArray();
 144:         } catch (Exception e) {
 145:             log.error(e.getMessage(), e);
 146:         }
 147:         return new byte[0];
 148:     }
```

### [17] role=component depth=4 class=com.shy.common.util.COSClientUtils sig=getCosClient() file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L142-L144 incomingBranch=None
```java
 142:     private COSClient getCosClient() {
 143:         return cosClient;
 144:     }
```

### [18] role=component depth=4 class=com.shy.common.util.COSClientUtils sig=genKey(java.lang.String,int) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L330-L333 incomingBranch=None
```java
 330:     public String genKey(String fileName, int mediaType) {
 331:         String prefix = mediaType == 1 ? config.getCdnAddress() : config.getVideoCdnAddress();
 332:         return prefix + fileName;
 333:     }
```

### [19] role=service depth=5 class=com.shy.db.service.impl.AdminServiceImpl sig=applyUserInfo(com.shy.db.entity.XhyAdmin,com.shy.db.entity.XhyUser) file=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L110-L118 incomingBranch=None
```java
 110:     private void applyUserInfo(XhyAdmin admin, XhyUser user) {
 111:         if (user == null) {
 112:             admin.setUsername(null);
 113:             admin.setMobile(null);
 114:             return;
 115:         }
 116:         admin.setUsername(user.getUsername());
 117:         admin.setMobile(user.getMobile());
 118:     }
```

### [20] role=service depth=5 class=com.shy.db.service.impl.UserServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116 incomingBranch=None
```java
 113:     @Override
 114:     public XhyUser getById(Long userId) {
 115:         return userQueryService.getById(userId);
 116:     }
```

### [21] role=service depth=5 class=com.shy.db.service.impl.ChamberBranchServiceImpl sig=getServiceRegionCodeIfServiceCentre(java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L647-L662 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=other depth=5 class=com.shy.common.export.excel.ExcelUtils sig=truncateExcelRows(java.util.List) file=xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L72-L90 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=other depth=5 class=com.shy.common.export.excel.ExcelUtils sig=cellStyle() file=xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L194-L212 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=other depth=5 class=com.shy.common.export.excel.ExcelUtils sig=customerStyle() file=xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L238-L260 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
