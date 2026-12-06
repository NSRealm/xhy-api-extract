# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::a14bb8dfea4af752`
- routeId: `a14bb8dfea4af752`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/chamberConfig/updateOfferApplyBranchConfig`
- resolvedPath: `/admin/chamberConfig/updateOfferApplyBranchConfig`
- controller: `AdminChamberConfigController`
- handlerSignature: `com.shy.admin.controller.AdminChamberConfigController#updateOfferApplyBranchConfig(com.shy.db.dto.UpdateOfferApplyBranchConfigDto)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminChamberConfigController.java`
- handlerSummary: 更新申请所属/机构可选范围配置
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [tenant.body-sh-id-rewrite] 管理端请求体 TenantShIdBody.shId 登录租户覆盖；evidence: `xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L24-L28`、`xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L24-L86`、`xhy-common/src/main/java/com/shy/common/dto/TenantShIdBody.java#L10-L18`、`xhy-common/src/main/java/com/shy/common/annotation/KeepBodyShId.java#L15-L19`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| dto | body | com.shy.db.dto.UpdateOfferApplyBranchConfigDto | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: zp_chamber_branch
- tablesWritten: xhy_global_config, zp_chamber_branch

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=DML | table=xhy_global_config | operation=globalConfigMapper.updateByPrimaryKeySelective(globalConfig) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L228 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #2 | kind=write | sqlOp=DML | table=zp_chamber_branch | operation=chamberBranchMapper.batchUpdateSelective(branches) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L616 | via=dao-method-heuristic
- #3 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L169 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
（无业务异常）

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.ChamberBranchServiceImpl | method=updateOfferApplyBranchConfig(com.shy.db.dto.UpdateOfferApplyBranchConfigDto) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L743

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_global_config ← operation=globalConfigMapper.updateByPrimaryKeySelective(globalConfig) callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L228
- 表 zp_chamber_branch ← operation=chamberBranchMapper.batchUpdateSelective(branches) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L616

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 0 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminChamberConfigController sig=updateOfferApplyBranchConfig(com.shy.db.dto.UpdateOfferApplyBranchConfigDto) file=xhy-api/src/main/java/com/shy/admin/controller/AdminChamberConfigController.java#L124-L129 incomingBranch=None
```java
 124:     @PostMapping("updateOfferApplyBranchConfig")
 125:     @Operation(summary = "更新申请所属/机构可选范围配置")
 126:     public Object updateOfferApplyBranchConfig(@Validated @RequestBody UpdateOfferApplyBranchConfigDto dto) {
 127:         chamberBranchService.updateOfferApplyBranchConfig(dto);
 128:         return ResponseUtil.ok();
 129:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ChamberBranchServiceImpl sig=updateOfferApplyBranchConfig(com.shy.db.dto.UpdateOfferApplyBranchConfigDto) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L742-L781 incomingBranch=None
```java
 742:     @Override
 743:     @Transactional(rollbackFor = Exception.class)
 744:     public void updateOfferApplyBranchConfig(UpdateOfferApplyBranchConfigDto dto) {
 745:         Integer shId = dto.getShId();
 746:         boolean memberMode = isMemberApplyMode(dto.getMode());
 747:         Set<Integer> personalIds = toIdSet(dto.getPersonalBranchIds());
 748:         Set<Integer> companyIds = toIdSet(dto.getCompanyBranchIds());
 749:         int chamberType = OfferApplyMemberTypeUtil.mergeType(
 750:                 Boolean.TRUE.equals(dto.getChamberPersonalChecked()),
 751:                 Boolean.TRUE.equals(dto.getChamberCompanyChecked()));
 752:         XhyGlobalConfig globalConfig = new XhyGlobalConfig();
 753:         globalConfig.setId(shId);
 754:         if (memberMode) {
 755:             globalConfig.setMemberApplyChamberMemberType(chamberType);
 756:         } else {
 757:             globalConfig.setOfferApplyChamberMemberType(chamberType);
 758:         }
 759:         chamberConfigService.updateGlobalConfigSelective(globalConfig);
 760: 
 761:         List<TkChamberBranch> branches = getChamberBranchesOnline(shId, null, null);
 762:         if (branches.isEmpty()) {
 763:             return;
 764:         }
 765:         Date now = new Date();
 766:         List<TkChamberBranch> updates = branches.stream().map(branch -> {
 767:             boolean personalChecked = personalIds.contains(branch.getId());
 768:             boolean companyChecked = companyIds.contains(branch.getId());
 769:             TkChamberBranch update = new TkChamberBranch();
 770:             update.setId(branch.getId());
 771:             int type = OfferApplyMemberTypeUtil.mergeType(personalChecked, companyChecked);
 772:             if (memberMode) {
 773:                 update.setMemberApplyMemberType(type);
 774:             } else {
 775:                 update.setOfferApplyMemberType(type);
 776:             }
 777:             update.setUpdateTime(now);
 778:             return update;
 779:         }).collect(Collectors.toList());
 780:         batchUpdate(updates);
 781:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ChamberBranchServiceImpl sig=isMemberApplyMode(java.lang.String) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L804-L806 incomingBranch=None
```java
 804:     private boolean isMemberApplyMode(String mode) {
 805:         return APPLY_BRANCH_MODE_MEMBER.equals(mode);
 806:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.ChamberBranchServiceImpl sig=toIdSet(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L820-L825 incomingBranch=None
```java
 820:     private Set<Integer> toIdSet(List<Integer> ids) {
 821:         if (ids == null || ids.isEmpty()) {
 822:             return Collections.emptySet();
 823:         }
 824:         return ids.stream().filter(Objects::nonNull).collect(Collectors.toSet());
 825:     }
```

### [5] role=other depth=2 class=com.shy.common.util.OfferApplyMemberTypeUtil sig=mergeType(boolean,boolean) file=xhy-common/src/main/java/com/shy/common/util/OfferApplyMemberTypeUtil.java#L40-L51 incomingBranch=None
```java
  40:     public static int mergeType(boolean personalChecked, boolean companyChecked) {
  41:         if (personalChecked && companyChecked) {
  42:             return BOTH;
  43:         }
  44:         if (personalChecked) {
  45:             return PERSONAL_ONLY;
  46:         }
  47:         if (companyChecked) {
  48:             return COMPANY_ONLY;
  49:         }
  50:         return NONE;
  51:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.ChamberConfigServiceImpl sig=updateGlobalConfigSelective(com.shy.db.entity.XhyGlobalConfig) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L225-L229 incomingBranch=None
```java
 225:     @Override
 226:     public void updateGlobalConfigSelective(XhyGlobalConfig globalConfig) {
 227:         globalConfig.setUpdateTime(new Date());
 228:         globalConfigMapper.updateByPrimaryKeySelective(globalConfig);
 229:     }
```

### [7] role=service depth=2 class=com.shy.db.service.impl.ChamberBranchServiceImpl sig=getChamberBranchesOnline(java.lang.Integer,java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L192-L195 incomingBranch=None
```java
 192:     @Override
 193:     public List<TkChamberBranch> getChamberBranchesOnline(Integer shId, Integer branchType, String branchName) {
 194:         return getChamberBranchesOnline(shId, branchType, branchName, null);
 195:     }
```

### [8] role=service depth=2 class=com.shy.db.service.impl.ChamberBranchServiceImpl sig=batchUpdate(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L614-L617 incomingBranch=None
```java
 614:     @Override
 615:     public void batchUpdate(List<TkChamberBranch> branches) {
 616:         chamberBranchMapper.batchUpdateSelective(branches);
 617:     }
```

### [9] role=service depth=3 class=com.shy.db.service.impl.ChamberBranchServiceImpl sig=getChamberBranchesOnline(java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L147-L149 incomingBranch=None
```java
 147:     private List<TkChamberBranch> getChamberBranchesOnline(Integer shId, Integer branchType, String branchName, Integer tagId) {
 148:         return queryChamberBranches(shId, branchType, branchName, tagId, true);
 149:     }
```

### [10] role=service depth=4 class=com.shy.db.service.impl.ChamberBranchServiceImpl sig=queryChamberBranches(java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer,boolean) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L151-L170 incomingBranch=None
```java
 151:     private List<TkChamberBranch> queryChamberBranches(Integer shId, Integer branchType, String branchName, Integer tagId, boolean onlineOnly) {
 152:         ZPExample example = new ZPExample(TkChamberBranch.class);
 153:         Example.Criteria criteria = example.or().andEqualTo("shId", shId)
 154:                 .andEqualTo("deleted", 0).andNotEqualTo("branchType", 3);
 155:         if (onlineOnly) {
 156:             criteria.andCondition(UPLINE_ONLINE_CONDITION);
 157:         }
 158:         if (branchType != null) {
 159:             criteria.andEqualTo("branchType", branchType);
 160:         }
 161:         if (branchName != null) {
 162:             criteria.andLike("branchName", "%" + branchName + "%");
 163:         }
 164:         if (tagId != null) {
 165:             criteria.andEqualTo("tagId", tagId);
 166:         }
 167:         example.setOrderByClause("branch_type,sort_order");
 168: 
 169:         return chamberBranchMapper.selectByExample(example);
 170:     }
```
