# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::bfbb65710ecfdf6a`
- routeId: `bfbb65710ecfdf6a`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/${minaCp.name}/wx/specialFile/getListWithRoleCode`
- resolvedPath: `/mina/wx/specialFile/getListWithRoleCode`
- controller: `WxSpecialFileController`
- handlerSignature: `com.shy.wx.controller.WxSpecialFileController#getListWithRoleCode(java.lang.Integer,java.lang.Integer,java.lang.Integer,com.shy.common.auth.entity.XhyPrincipal,java.lang.Integer,java.lang.String)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxSpecialFileController.java`
- handlerSummary: 
- handlerDoc: 列表不带文件url @return
- authLevel: `mina_bearer_or_legacy`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.mina-anonymous] 会员端 /mina/** 匿名准入；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.login-info] @LoginInfo 完整登录主体 XhyPrincipal 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L21`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/LoginInfoResolver.java#L30-L57`、`xhy-common/src/main/java/com/shy/common/annotation/LoginInfo.java#L14-L18`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | query | java.lang.Integer | True |  |  |
| page | query | java.lang.Integer | False | 1 |  |
| size | query | java.lang.Integer | False | 10 |  |
| principal | context | com.shy.common.auth.entity.XhyPrincipal | False |  | auth.loginInfo |
| tagId | query | java.lang.Integer | False |  |  |
| keyword | query | java.lang.String | False |  |  |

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
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SpecialFileServiceImpl.java#L166`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SpecialFileServiceImpl.java#L166`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_company_employee_permission, xhy_global_config, xhy_member, xhy_member_offer, xhy_member_user, xhy_tag, xhy_tag_subject, xhy_user, zp_chamber_branch, zp_expert_info, zp_job, zp_role, zp_special_file
- tablesWritten: zp_role

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_special_file | operation=specialFileMapper.getListWithPermission(shId,roleCode,memberTagIds,showAll,tagId,keyword) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SpecialFileServiceImpl.java#L172 | xmlEvidence=xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/ZpSpecialFileMapper.xml#L28-50 | dynamicTags=foreach/if
- #2 | kind=read | sqlOp=SELECT | table=xhy_global_config | operation=globalConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L58 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #3 | kind=write | sqlOp=DML | table=zp_role | operation=roleMapper.batchInsertSelective(list) | branch=L36 if (roleList == null || roleList.isEmpty()) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L43 | via=dao-method-heuristic
- #4 | kind=read | sqlOp=SELECT | table=xhy_tag_subject | operation=subjectMapper.selectByExample(example) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/TagServiceImpl.java#L282 | via=SelectByExampleMapper.selectByExample
- #5 | kind=read | sqlOp=SELECT | table=zp_role | operation=roleMapper.selectByExample(example) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L213 | via=SelectByExampleMapper.selectByExample
- #6 | kind=read | sqlOp=SELECT | table=xhy_tag | operation=tagMapper.selectByExample(example) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/TagServiceImpl.java#L326 | via=SelectByExampleMapper.selectByExample
- #7 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | branch=L49 if (CollUtil.isNotEmpty(user.getMemberInfos())) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L874 | via=SelectByExampleMapper.selectByExample
- #8 | kind=read | sqlOp=SELECT | table=zp_expert_info | operation=expertInfoMapper.selectByExampleLimitOne(example) | branch=L75 if (Objects.equals(roleCode,RoleLevelEnum.GUEST.getRoleCode()) && Objects.equals(resourceId,EmployeeReso...) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L76 | via=dao-method-heuristic
- #9 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L64 | via=SelectByExampleMapper.selectByExample
- #10 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #11 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExampleLimitOne(example) | branch=L106 if (hasAuthority) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L154 | via=dao-method-heuristic
- #12 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.getRoleByMemberId(shId,memberId) | branch=L106 if (hasAuthority) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRoleServiceImpl.java#L35 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L768-778
- #13 | kind=read | sqlOp=SELECT | table=zp_job | operation=memberMapper.getRoleByMemberId(shId,memberId) | branch=L106 if (hasAuthority) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRoleServiceImpl.java#L35 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L768-778
- #14 | kind=read | sqlOp=SELECT | table=zp_role | operation=memberMapper.getRoleByMemberId(shId,memberId) | branch=L106 if (hasAuthority) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRoleServiceImpl.java#L35 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L768-778
- #15 | kind=read | sqlOp=SELECT | table=xhy_company_employee_permission | operation=companyEmployeePermissionMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyCompanyEmployeePermissionServiceImpl.java#L49 | via=dao-method-heuristic
- #16 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getMemberInfoByUserId(userId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #17 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getMemberInfoByUserId(userId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #18 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L37 | via=SelectByExampleMapper.selectByExample
- #19 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131 | via=SelectByExampleMapper.selectByExample
- #20 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332 | via=SelectByExampleMapper.selectByExample
- #21 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L165 if (chamberSetting == null) | snippet=new ValidateException("invalid argument!") | ev=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SpecialFileServiceImpl.java#L166

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=43 | reason=LLM 源码切片仅保留前 24/43 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 zp_role ← operation=roleMapper.batchInsertSelective(list) callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L43；branch=L36 if (roleList == null || roleList.isEmpty())

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 7 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxSpecialFileController sig=getListWithRoleCode(java.lang.Integer,java.lang.Integer,java.lang.Integer,com.shy.common.auth.entity.XhyPrincipal,java.lang.Integer,java.lang.String) file=xhy-api/src/main/java/com/shy/wx/controller/WxSpecialFileController.java#L39-L52 incomingBranch=None
```java
  39:     /**
  40:      * 列表不带文件url
  41:      *
  42:      * @return
  43:      */
  44:     @GetMapping("/getListWithRoleCode")
  45:     public Object getListWithRoleCode(@RequestParam Integer shId, @RequestParam(defaultValue = "1") Integer page,
  46:                                       @RequestParam(defaultValue = "10") Integer size,
  47:                                       @LoginInfo XhyPrincipal principal,
  48:                                       @RequestParam(required = false)  Integer tagId,
  49:                                       @RequestParam(required = false) String keyword) {
  50:         Map<String, Object> map = specialFileService.getListWithRoleCode(shId, page, size, principal, tagId, keyword);
  51:         return ResponseUtil.ok(map);
  52:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.SpecialFileServiceImpl sig=getListWithRoleCode(java.lang.Integer,java.lang.Integer,java.lang.Integer,com.shy.common.auth.entity.XhyPrincipal,java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SpecialFileServiceImpl.java#L328-L331 incomingBranch=None
```java
 328:     @Override
 329:     public Map<String, Object> getListWithRoleCode(Integer shId, Integer page, Integer size, XhyPrincipal principal, Integer tagId, String keyword) {
 330:         return getListWithRoleCode(shId, page, size, principal.getUserId(), principal.getMemberId(), tagId, keyword);
 331:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.SpecialFileServiceImpl sig=getListWithRoleCode(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SpecialFileServiceImpl.java#L333-L355 incomingBranch=None
```java
 333:     @Override
 334:     public Map<String, Object> getListWithRoleCode(Integer shId, Integer page, Integer size, Long userId, Long memberId,
 335:                                                    Integer tagId, String keyword) {
 336:         //根据当前用户的userId memberId 和资源 去获取角色 roleCode
 337:         Integer roleCode = resourcePermissionSpi.getUserRoleCode(shId, userId, EmployeeResourceEnum.SPECIAL_FILE_ACCESS.getResourceId());
 338: 
 339:         //根据roleCode 获取文件库集合
 340:         List<ZpSpecialFile> list = getSpecialFilesWithRoleCode(shId, page, size, roleCode, userId, tagId, keyword);
 341: 
 342:         //设置每一个文件的文件地址为空
 343:         list.forEach(e -> {
 344:             e.setFileUrl(null);
 345:         });
 346: 
 347:         //设置文件许可
 348:         setFilePermission(shId, list);
 349: 
 350:         Map<String, Object> map = new HashMap<>();
 351:         map.put("total", ((int) PageInfo.of(list).getTotal()));
 352:         map.put("list", list);
 353: 
 354:         return map;
 355:     }
```

### [4] role=component depth=3 class=com.shy.db.member.spi.ResourcePermissionSpiImpl sig=getUserRoleCode(java.lang.Integer,java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/ResourcePermissionSpiImpl.java#L56-L59 incomingBranch=None
```java
  56:     @Override
  57:     public Integer getUserRoleCode(Integer shId, Long userId, Integer resourceId) {
  58:         return userPermissionService.getRoleCodeByResourceId(shId, userId, resourceId);
  59:     }
```

### [5] role=service depth=3 class=com.shy.db.service.impl.SpecialFileServiceImpl sig=getSpecialFilesWithRoleCode(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SpecialFileServiceImpl.java#L162-L173 incomingBranch=None
```java
 162:     private List<ZpSpecialFile> getSpecialFilesWithRoleCode(Integer shId, Integer page, Integer size, Integer roleCode,
 163:                                                          Long userId, Integer tagId, String keyword) {
 164:         XhyGlobalConfig chamberSetting = chamberConfigService.getGlobalConfig(shId);
 165:         if (chamberSetting == null) {
 166:             throw new ValidateException("invalid argument!");
 167:         }
 168:         boolean showAll = Boolean.TRUE.equals(chamberSetting.getFileShowAll());
 169:         List<Integer> memberTagIds = showAll ? Collections.emptyList() : getReadableMemberTagIds(shId, userId);
 170:         // 权限条件在分页前执行，避免总数和翻页结果不一致。
 171:         PageHelper.startPage(page, size);
 172:         return specialFileMapper.getListWithPermission(shId, roleCode, memberTagIds, showAll, tagId, keyword);
 173:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.SpecialFileServiceImpl sig=setFilePermission(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SpecialFileServiceImpl.java#L93-L111 incomingBranch=None
```java
  93:     private void setFilePermission(Integer shId, List<ZpSpecialFile> list) {
  94:         List<ZpRole> roleList = roleService.getList(shId);
  95:         Map<Integer, String> roleNameMap = roleList.stream().filter(e -> e.getRoleCode() < 4)
  96:                 .collect(Collectors.toMap(ZpRole::getRoleCode, ZpRole::getRoleName));
  97:         List<Integer> tagIds = list.stream()
  98:                 .filter(e -> Objects.equals(e.getPermissionType(), ZpSpecialFile.PERMISSION_BY_MEMBER_TAG))
  99:                 .map(ZpSpecialFile::getPermissionTagId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
 100:         Map<Integer, String> tagNameMap = tagService.getTagByIds(tagIds).stream()
 101:                 .filter(e -> Objects.equals(shId, e.getShId()))
 102:                 .collect(Collectors.toMap(XhyTag::getId, XhyTag::getTagName));
 103:         list.forEach(e -> {
 104:             // permission 是各端共用的展示名称，等级与标签都只返回名称本身，避免各端再裁剪前缀
 105:             if (Objects.equals(e.getPermissionType(), ZpSpecialFile.PERMISSION_BY_MEMBER_TAG)) {
 106:                 e.setPermission(tagNameMap.getOrDefault(e.getPermissionTagId(), "已删除"));
 107:             } else {
 108:                 e.setPermission(roleNameMap.getOrDefault(e.getRoleCode(), RoleLevelEnum.VISITOR.getDesc()));
 109:             }
 110:         });
 111:     }
```

### [7] role=service depth=4 class=com.shy.db.service.impl.UserPermissionServiceImpl sig=getRoleCodeByResourceId(java.lang.Integer,java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserPermissionServiceImpl.java#L35-L82 incomingBranch=None
```java
  35:     @Override
  36:     public Integer getRoleCodeByResourceId(Integer shId, Long userId, Integer resourceId) {
  37:         if (userId == null || userId == 0L) {
  38:             return RoleLevelEnum.VISITOR.getRoleCode();
  39:         }
  40:         XhyUser user = memberUserService.getByIdWithMemberInfo(userId);
  41:         if (user == null || user.getDeleted() == null || user.getDeleted()) {
  42:             return RoleLevelEnum.VISITOR.getRoleCode();
  43:         }
  44:         if (!user.getShId().equals(shId)) {
  45:             return RoleLevelEnum.VISITOR.getRoleCode();
  46:         }
  47: 
  48:         //先取会员的权限
  49:         if (CollUtil.isNotEmpty(user.getMemberInfos())) {
  50:             List<Integer> jobIds = user.getMemberInfos().stream().map(XhyMember::getJobId).collect(Collectors.toList());
  51:             TKJob maxJob = jobService.getMaxJob(jobIds);
  52:             if (maxJob != null) {
  53:                 return maxJob.getRoleCode();
  54:             }
  55:         }
  56: 
  57:         //再取任职的权限
  58:         if (CollUtil.isNotEmpty(user.getOffers())) {
  59:             List<Integer> jobIds = user.getOffers().stream()
  60:                     .map(XhyMemberOffer::getJobId).collect(Collectors.toList());
  61:             TKJob maxJob = jobService.getMaxJob(jobIds);
  62:             if (maxJob != null) {
  63:                 return maxJob.getRoleCode();
  64:             }
  65:         }
  66: 
  67:         //再取单位的权限
  68:         Integer roleCode = RoleLevelEnum.GUEST.getRoleCode();
  69:         // 有单位 返回会员单位的角色
  70:         if (user.getCompanyId() != null && user.getCompanyId() != 0L) {
  71:             roleCode = companyEmployeePermissionService.getRoleCodeByResourceId(userId, resourceId);
  72:         }
  73: 
  74:         // 到这里如果还是访客的角色 并且当前是文件库的资源 则去寻找专家身份 =》 role 则变成 会员
  75:         if (Objects.equals(roleCode, RoleLevelEnum.GUEST.getRoleCode())
  76:                 && Objects.equals(resourceId, EmployeeResourceEnum.SPECIAL_FILE_ACCESS.getResourceId())) {
  77:             ZpExpertInfo expertInfo = expertService.getByUserId(userId);
  78:             roleCode = (expertInfo == null ? RoleLevelEnum.GUEST.getRoleCode() : RoleLevelEnum.MEMBER.getRoleCode());
  79:         }
  80: 
  81:         return roleCode;
  82:     }
```

### [8] role=service depth=4 class=com.shy.db.service.impl.ChamberConfigServiceImpl sig=getGlobalConfig(java.lang.Integer) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L56-L59 incomingBranch=None
```java
  56:     @Override
  57:     public XhyGlobalConfig getGlobalConfig(Integer shId) {
  58:         return globalConfigMapper.selectByPrimaryKey(shId);
  59:     }
```

### [9] role=service depth=4 class=com.shy.db.service.impl.SpecialFileServiceImpl sig=getReadableMemberTagIds(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SpecialFileServiceImpl.java#L113-L134 incomingBranch=None
```java
 113:     private List<Integer> getReadableMemberTagIds(Integer shId, Long userId) {
 114:         if (userId == null || userId <= 0) {
 115:             return Collections.emptyList();
 116:         }
 117:         UserBo user = memberUserSpi.getByIdWithMemberInfo(userId);
 118:         if (user == null || !Boolean.FALSE.equals(user.getDeleted()) || !Objects.equals(shId, user.getShId())) {
 119:             return Collections.emptyList();
 120:         }
 121:         // 按登录人的全部会员关系授权；会费到期不影响标签权限。
 122:         List<Long> memberIds = user.getMemberInfos().stream()
 123:                 .filter(e -> Objects.equals(shId, e.getShId()) && Boolean.FALSE.equals(e.getDeleted()))
 124:                 .filter(e -> isMemberReader(e, userId))
 125:                 .map(MemberBo::getId).distinct().collect(Collectors.toList());
 126:         // 普通员工不在代表人、联络人会籍中，仅在员工权限配置允许时继承所属单位的标签。
 127:         memberIds.addAll(resourcePermissionSpi.getEmployeeTagMemberIds(shId, user.getCompanyId(),
 128:                 user.getAuthStatus(), EmployeeResourceEnum.SPECIAL_FILE_ACCESS.getResourceId()));
 129:         List<Integer> tagIds = tagService.getTagIdsBySubjectIds(shId, memberIds, 1).values().stream()
 130:                 .flatMap(Collection::stream).distinct().collect(Collectors.toList());
 131:         return tagService.getTagByIds(tagIds).stream()
 132:                 .filter(e -> Objects.equals(shId, e.getShId()))
 133:                 .map(XhyTag::getId).collect(Collectors.toList());
 134:     }
```

### [10] role=service depth=4 class=com.shy.db.service.impl.RoleServiceImpl sig=getList(java.lang.Integer) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L33-L47 incomingBranch=None
```java
  33:     @Override
  34:     public List<ZpRole> getList(Integer shId) {
  35:         List<ZpRole> roleList = getRolesByShId(shId);
  36:         if (roleList == null || roleList.isEmpty()) {
  37:             List<ZpRole> list = getRolesByShId(0);
  38:             list.forEach(e -> {
  39:                 e.setShId(shId);
  40:                 e.setRoleCode(e.getRoleCode());
  41:                 e.setId(null);
  42:             });
  43:             roleMapper.batchInsertSelective(list);
  44:             return getRolesByShId(shId);
  45:         }
  46:         return roleList;
  47:     }
```

### [11] role=service depth=4 class=com.shy.db.service.impl.TagServiceImpl sig=getTagByIds(java.util.List) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/TagServiceImpl.java#L311-L314 incomingBranch=None
```java
 311:     @Override
 312:     public List<XhyTag> getTagByIds(List<Integer> tagIds) {
 313:         return getTagByIds(tagIds, null);
 314:     }
```

### [12] role=service depth=5 class=com.shy.db.service.impl.MemberUserServiceImpl sig=getByIdWithMemberInfo(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L132-L136 incomingBranch=None
```java
 132:     @Override
 133:     public XhyUser getByIdWithMemberInfo(Long userId) {
 134:         // 实现已迁至 MemberUserQueryService，此处保留对外方法做转发（#4049 环1）
 135:         return memberUserQueryService.getByIdWithMemberInfo(userId);
 136:     }
```

### [13] role=service depth=5 class=com.shy.db.service.impl.JobServiceImpl sig=getMaxJob(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L1007-L1024 incomingBranch=L49 if (CollUtil.isNotEmpty(user.getMemberInfos()))
```java
1007:     @Override
1008:     public TKJob getMaxJob(List<Integer> jobIds){
1009:         if(CommonUtil.collectionIsNull(jobIds)){
1010:             return null;
1011:         }
1012: 
1013:         // 获取这些职务id中职级最高的 jobLevelId
1014:         List<TKJob> jobList = findByIds(jobIds);
1015:         if(CommonUtil.collectionIsNull(jobList)){
1016:             return null;
1017:         }
1018: 
1019:         // 筛选出职级最高的（roleCode最小的）
1020:         return jobList.stream()
1021:                 .filter(e -> e.getRoleCode() != null)
1022:                 .min(Comparator.comparingInt(TKJob::getRoleCode))
1023:                 .orElse(jobList.get(0));
1024:     }
```

### [14] role=service depth=5 class=com.shy.db.service.impl.XhyCompanyEmployeePermissionServiceImpl sig=getRoleCodeByResourceId(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyCompanyEmployeePermissionServiceImpl.java#L86-L94 incomingBranch=L70 if (user.getCompanyId() != null && user.getCompanyId() != 0L)
```java
  86:     @Override
  87:     public Integer getRoleCodeByResourceId(Long userId, Integer resourceId) {
  88:         XhyUser theUser = userService.getById(userId);
  89:         if (theUser == null || theUser.getCompanyId() == 0L) {
  90:             return RoleLevelEnum.GUEST.getRoleCode();
  91:         }
  92: 
  93:         return getRoleCodeByResourceId(theUser.getShId(), theUser.getCompanyId(), theUser.getAuthStatus(), resourceId);
  94:     }
```

### [15] role=service depth=5 class=com.shy.db.service.impl.ExpertServiceImpl sig=getByUserId(java.lang.Long) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertServiceImpl.java#L211-L214 incomingBranch=L75 if (Objects.equals(roleCode,RoleLevelEnum.GUEST.getRoleCode()) && Objects.equals(resourceId,EmployeeReso...)
```java
 211:     @Override
 212:     public ZpExpertInfo getByUserId(Long userId) {
 213:         return expertCoreService.getByUserId(userId);
 214:     }
```

### [16] role=service depth=5 class=com.shy.db.member.spi.MemberUserSpiImpl sig=getByIdWithMemberInfo(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L66-L84 incomingBranch=None
```java
  66:     @Override
  67:     public UserBo getByIdWithMemberInfo(Long userId) {
  68:         if (userId == null) {
  69:             return null;
  70:         }
  71:         XhyUser user = memberUserQueryService.getByIdWithMemberInfo(userId);
  72:         if (user == null) {
  73:             return null;
  74:         }
  75:         UserBo bo = new UserBo();
  76:         BeanUtils.copyProperties(user, bo, "memberInfos");
  77:         List<XhyMember> memberInfos = user.getMemberInfos();
  78:         if (memberInfos != null && !memberInfos.isEmpty()) {
  79:             bo.setMemberInfos(memberInfos.stream().map(XhyMember::toBo).collect(Collectors.toList()));
  80:         } else {
  81:             bo.setMemberInfos(new ArrayList<>(0));
  82:         }
  83:         return bo;
  84:     }
```

### [17] role=service depth=5 class=com.shy.db.service.impl.SpecialFileServiceImpl sig=isMemberReader(com.shy.common.bo.MemberBo,java.lang.Long) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SpecialFileServiceImpl.java#L136-L145 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=component depth=5 class=com.shy.db.member.spi.ResourcePermissionSpiImpl sig=getEmployeeTagMemberIds(java.lang.Integer,java.lang.Long,java.lang.Boolean,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/ResourcePermissionSpiImpl.java#L61-L75 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=service depth=5 class=com.shy.db.service.impl.TagServiceImpl sig=getTagIdsBySubjectIds(java.lang.Integer,java.util.List,java.lang.Integer) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/TagServiceImpl.java#L273-L284 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=5 class=com.shy.db.service.impl.RoleServiceImpl sig=getRolesByShId(java.lang.Integer) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L209-L214 incomingBranch=None
```java
 209:     private List<ZpRole> getRolesByShId(Integer shId) {
 210:         ZPExample example = new ZPExample(ZpRole.class);
 211:         example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
 212:         example.setOrderByClause("role_code");
 213:         return roleMapper.selectByExample(example);
 214:     }
```

### [21] role=service depth=5 class=com.shy.db.service.impl.TagServiceImpl sig=getTagByIds(java.util.List,java.lang.Integer) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/TagServiceImpl.java#L316-L327 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=service depth=6 class=com.shy.db.service.impl.MemberUserQueryServiceImpl sig=getByIdWithMemberInfo(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L42-L50 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=6 class=com.shy.db.service.impl.JobServiceImpl sig=findByIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L866-L875 incomingBranch=L49 if (CollUtil.isNotEmpty(user.getMemberInfos()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=6 class=com.shy.db.service.impl.UserServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116 incomingBranch=L70 if (user.getCompanyId() != null && user.getCompanyId() != 0L)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
