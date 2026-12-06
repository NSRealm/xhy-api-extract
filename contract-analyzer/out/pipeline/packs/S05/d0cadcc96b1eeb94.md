# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::d0cadcc96b1eeb94`
- routeId: `d0cadcc96b1eeb94`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/${minaCp.name}/wx/getToolbarPurview`
- resolvedPath: `/mina/wx/getToolbarPurview`
- controller: `WxHomeController`
- handlerSignature: `com.shy.wx.controller.WxHomeController#getToolbarPurview(java.lang.Integer,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxHomeController.java`
- handlerSummary: 获取专家申请工具栏权限
- authLevel: `mina_bearer_or_legacy`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.mina-anonymous] 会员端 /mina/** 匿名准入；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.request-user] @RequestUser 当前登录用户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L20`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestUserResolver.java#L31-L70`、`xhy-common/src/main/java/com/shy/common/annotation/RequestUser.java#L14-L23`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | query | java.lang.Integer | True |  |  |
| userId | context | java.lang.Long | False |  | auth.user |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_member, xhy_member_offer, xhy_member_user, xhy_user, zp_chamber_branch, zp_expert_apply_describe, zp_job
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_expert_apply_describe | operation=expertApplyDescribeMapper.selectOneByExample(example) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L113 | via=SelectOneByExampleMapper.selectOneByExample
- #2 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | branch=L955 switch (toolbarPurview) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #3 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getMemberInfoByUserId(userId) | branch=L965 if (!Boolean.TRUE.equals(expertApplyDescribe.getOnlyCompanyMember())) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #4 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getMemberInfoByUserId(userId) | branch=L965 if (!Boolean.TRUE.equals(expertApplyDescribe.getOnlyCompanyMember())) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #5 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectByExample(example) | branch=L965 if (!Boolean.TRUE.equals(expertApplyDescribe.getOnlyCompanyMember())) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L37 | via=SelectByExampleMapper.selectByExample
- #6 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | branch=L965 if (!Boolean.TRUE.equals(expertApplyDescribe.getOnlyCompanyMember())) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131 | via=SelectByExampleMapper.selectByExample
- #7 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | branch=L965 if (!Boolean.TRUE.equals(expertApplyDescribe.getOnlyCompanyMember())) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332 | via=SelectByExampleMapper.selectByExample
- #8 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | branch=L965 if (!Boolean.TRUE.equals(expertApplyDescribe.getOnlyCompanyMember())) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
（无业务异常）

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
- 本接口共 7 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxHomeController sig=getToolbarPurview(java.lang.Integer,java.lang.Long) file=xhy-api/src/main/java/com/shy/wx/controller/WxHomeController.java#L141-L147 incomingBranch=None
```java
 141:     @GetMapping("getToolbarPurview")
 142:     @Operation(summary="获取专家申请工具栏权限")
 143:     public Object getToolbarPurview(@RequestParam(name = "shId") Integer shId,
 144:                                      @RequestUser(false) Long userId) {
 145:         Map<String, Object> map = expertApplyService.getToolbarPurview(shId, userId);
 146:         return ResponseUtil.ok(map);
 147:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ExpertApplyServiceImpl sig=getToolbarPurview(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L916-L977 incomingBranch=None
```java
 916:     @Override
 917:     public Map<String, Object> getToolbarPurview(Integer shId, Long userId) {
 918:         // 先给结果集初始值
 919:         Map<String, Object> result = new HashMap<>(4);
 920:         result.put("hasAuthority", true);
 921:         result.put("toolbarPurview", 0);
 922: 
 923:         // 取出专家入库的权限值
 924:         ZpExpertApplyDescribe expertApplyDescribe = getApplyDescribeByShId(shId);
 925:         if (expertApplyDescribe == null) {
 926:             return result;
 927:         }
 928:         if (Boolean.TRUE.equals(expertApplyDescribe.getOnlyCompanyMember())) {
 929:             if (userId == null || userId <= 0) {
 930:                 result.put("hasAuthority", false);
 931:                 result.put("toolbarPurview", 1);
 932:                 return result;
 933:             }
 934:             if (!isCompanyMember(shId, userId)) {
 935:                 result.put("hasAuthority", false);
 936:                 result.put("toolbarPurview", 4);
 937:                 result.put("message", "仅限会员单位推荐专家，请联系秘书处。");
 938:                 return result;
 939:             }
 940:         }
 941:         if (expertApplyDescribe.getApplyUserType() == null) {
 942:             return result;
 943:         }
 944:         Integer toolbarPurview = expertApplyDescribe.getApplyUserType();
 945:         result.put("toolbarPurview", toolbarPurview);
 946: 
 947:         // 如果权限值大于等于1 先检测有没有授权手机号
 948:         if (toolbarPurview >= 1 && (userId == null || userId <= 0)) {
 949:             result.put("hasAuthority", false);
 950:             result.put("toolbarPurview", 1);
 951:             return result;
 952:         }
 953: 
 954:         // 判断该用户是否有权限
 955:         switch (toolbarPurview) {
 956:             // 授权了手机号且要有用户名
 957:             case 2:
 958:                 XhyUser theUser = userService.getById(userId);
 959:                 if (theUser == null || StringUtils.isBlank(theUser.getUsername())) {
 960:                     result.put("hasAuthority", false);
 961:                 }
 962:                 break;
 963:             // 要有会员身份
 964:             case 3:
 965:                 if (!Boolean.TRUE.equals(expertApplyDescribe.getOnlyCompanyMember())) {
 966:                     UserBo user = memberUserSpi.getByIdWithMemberInfo(userId);
 967:                     if (user == null || user.getMemberInfos().isEmpty()) {
 968:                         result.put("hasAuthority", false);
 969:                     }
 970:                 }
 971:                 break;
 972:             default:
 973:                 break;
 974:         }
 975: 
 976:         return result;
 977:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ExpertApplyServiceImpl sig=getApplyDescribeByShId(java.lang.Integer) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L109-L114 incomingBranch=None
```java
 109:     @Override
 110:     public ZpExpertApplyDescribe getApplyDescribeByShId(Integer shId) {
 111:         ZPExample example = new ZPExample(ZpExpertApplyDescribe.class);
 112:         example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
 113:         return expertApplyDescribeMapper.selectOneByExample(example);
 114:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.ExpertApplyServiceImpl sig=isCompanyMember(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L125-L135 incomingBranch=L928 if (Boolean.TRUE.equals(expertApplyDescribe.getOnlyCompanyMember()))
```java
 125:     private boolean isCompanyMember(Integer shId, Long userId) {
 126:         if (userId == null || userId <= 0) {
 127:             return false;
 128:         }
 129:         // 复用代表人、联络人会籍关系，不把普通工作单位关联视为推荐资格。
 130:         UserBo user = memberUserSpi.getByIdWithMemberInfo(userId);
 131:         return user != null && !Boolean.TRUE.equals(user.getDeleted()) && Objects.equals(shId, user.getShId())
 132:                 && user.getMemberInfos().stream().anyMatch(member -> Objects.equals(shId, member.getShId())
 133:                 && !Boolean.TRUE.equals(member.getDeleted())
 134:                 && Objects.equals(member.getMemberType(), MemberTypeEnum.COMPANY.getMemberType()));
 135:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.UserServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116 incomingBranch=L955 switch (toolbarPurview)
```java
 113:     @Override
 114:     public XhyUser getById(Long userId) {
 115:         return userQueryService.getById(userId);
 116:     }
```

### [6] role=service depth=2 class=com.shy.db.member.spi.MemberUserSpiImpl sig=getByIdWithMemberInfo(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L66-L84 incomingBranch=L965 if (!Boolean.TRUE.equals(expertApplyDescribe.getOnlyCompanyMember()))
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

### [7] role=service depth=3 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47 incomingBranch=L955 switch (toolbarPurview)
```java
  41:     @Override
  42:     public XhyUser getById(Long userId) {
  43:         if (userId == null) {
  44:             return null;
  45:         }
  46:         return userMapper.selectByPrimaryKey(userId);
  47:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.MemberUserQueryServiceImpl sig=getByIdWithMemberInfo(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L42-L50 incomingBranch=L965 if (!Boolean.TRUE.equals(expertApplyDescribe.getOnlyCompanyMember()))
```java
  42:     @Override
  43:     public XhyUser getByIdWithMemberInfo(Long userId) {
  44:         XhyUser user = userQueryService.getById(userId);
  45:         if (user == null) {
  46:             return null;
  47:         }
  48:         setMemberInfos(user);
  49:         return user;
  50:     }
```

### [9] role=service depth=4 class=com.shy.db.service.impl.MemberUserQueryServiceImpl sig=setMemberInfos(com.shy.db.entity.XhyUser) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L61-L91 incomingBranch=L965 if (!Boolean.TRUE.equals(expertApplyDescribe.getOnlyCompanyMember()))
```java
  61:     @Override
  62:     public void setMemberInfos(XhyUser user) {
  63:         if (user == null) {
  64:             return;
  65:         }
  66:         //获取用户所有关联的会员信息
  67:         List<XhyMember> memberList = getMemberInfoByUserId(user.getId(), null);
  68:         memberList = new ArrayList<>(memberList.stream()
  69:                 .collect(Collectors.toMap(XhyMember::getId, e -> e, (o1, o2) -> o1))
  70:                 .values());
  71:         user.setMemberInfos(memberList);
  72:         List<XhyMemberOffer> offerList = memberOfferQuerySupport.getByUserId(user.getShId(), user.getId());
  73:         // 补「分支名+职务」：jobName 是 @Transient，不补前端会显示 null
  74:         memberOfferJobNameSupport.fillJobName(offerList);
  75:         user.setOffers(offerList);
  76: 
  77:         if (!memberList.isEmpty()) {
  78:             XhyMember member = memberQueryService.getNotExpiredMemberId(memberList);
  79:             if (member != null) {
  80:                 user.setMemberId(member.getId());
  81:                 user.setJobName(member.getJobName());
  82:                 user.setUserType(member.getUserType());
  83:             } else {
  84:                 user.setMemberId(0L);
  85:                 user.setUserType(UserTypeEnum.GUEST_OTHER.getUserType());
  86:             }
  87:         } else {
  88:             user.setMemberId(0L);
  89:             user.setUserType(UserTypeEnum.GUEST_OTHER.getUserType());
  90:         }
  91:     }
```

### [10] role=service depth=5 class=com.shy.db.service.impl.MemberUserQueryServiceImpl sig=getMemberInfoByUserId(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L125-L132 incomingBranch=L965 if (!Boolean.TRUE.equals(expertApplyDescribe.getOnlyCompanyMember()))
```java
 125:     @Override
 126:     public List<XhyMember> getMemberInfoByUserId(Long userId, Integer memberType) {
 127:         List<XhyMember> members = memberUserMapper.getMemberInfoByUserId(userId);
 128:         List<XhyMember> memberList = memberQueryService.getByUserId(userId);
 129:         memberList.addAll(members);
 130:         memberList.removeIf(e -> memberType != null && !e.getMemberType().equals(memberType));
 131:         return memberList;
 132:     }
```

### [11] role=component depth=5 class=com.shy.db.service.support.MemberOfferQuerySupport sig=getByUserId(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L26-L38 incomingBranch=L965 if (!Boolean.TRUE.equals(expertApplyDescribe.getOnlyCompanyMember()))
```java
  26:     /**
  27:      * 按用户查有效任职（offerStatus=1）；shId 为空时不限定协会，与 MemberOfferQueryService.getByUserId 口径一致
  28:      */
  29:     public List<XhyMemberOffer> getByUserId(Integer shId, Long userId) {
  30:         ZPExample example = new ZPExample(XhyMemberOffer.class);
  31:         ZPExample.Criteria criteria = example.or().andEqualTo("userId", userId)
  32:                 .andEqualTo("offerStatus", 1)
  33:                 .andEqualTo("deleted", 0);
  34:         if (shId != null) {
  35:             criteria.andEqualTo("shId", shId);
  36:         }
  37:         return memberOfferMapper.selectByExample(example);
  38:     }
```

### [12] role=component depth=5 class=com.shy.db.service.support.MemberOfferJobNameSupport sig=fillJobName(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferJobNameSupport.java#L32-L46 incomingBranch=L965 if (!Boolean.TRUE.equals(expertApplyDescribe.getOnlyCompanyMember()))
```java
  32:     /**
  33:      * 批量补全任职的 jobName：总会取职务，分支取「分支名 + 职务」（与原 MemberOfferQueryService.fillJobName 口径一致）
  34:      */
  35:     public void fillJobName(List<XhyMemberOffer> memberOffers) {
  36:         if (memberOffers == null || memberOffers.isEmpty()) {
  37:             return;
  38:         }
  39:         List<Integer> jobIds = memberOffers.stream().map(XhyMemberOffer::getJobId).distinct().collect(Collectors.toList());
  40:         List<Integer> branchIds = memberOffers.stream().map(XhyMemberOffer::getBranchId).distinct().collect(Collectors.toList());
  41:         Map<Integer, String> branchMap = chamberBranchService.getByIds(branchIds);
  42:         Map<Integer, TKJob> jobMap = memberJobQueryService.getByIds(jobIds);
  43:         memberOffers.forEach(e ->
  44:                 e.setJobName(branchMap.getOrDefault(e.getBranchId(), "")
  45:                         + jobMap.getOrDefault(e.getJobId(), new TKJob()).getJobName()));
  46:     }
```

### [13] role=service depth=5 class=com.shy.db.service.impl.MemberQueryServiceImpl sig=getNotExpiredMemberId(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L80-L90 incomingBranch=L77 if (!memberList.isEmpty())
```java
  80:     @Override
  81:     public XhyMember getNotExpiredMemberId(List<XhyMember> memberInfos) {
  82:         if (CollUtil.isNotEmpty(memberInfos)) {
  83:             for (XhyMember member : memberInfos) {
  84:                 if (isNotExpired(member)) {
  85:                     return member;
  86:                 }
  87:             }
  88:         }
  89:         return null;
  90:     }
```

### [14] role=service depth=6 class=com.shy.db.service.impl.MemberQueryServiceImpl sig=getByUserId(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L127-L132 incomingBranch=L965 if (!Boolean.TRUE.equals(expertApplyDescribe.getOnlyCompanyMember()))
```java
 127:     @Override
 128:     public List<XhyMember> getByUserId(Long userId) {
 129:         ZPExample example = new ZPExample(XhyMember.class);
 130:         example.and().andEqualTo("userId", userId).andEqualTo("deleted", 0);
 131:         return memberMapper.selectByExample(example);
 132:     }
```

### [15] role=service depth=6 class=com.shy.db.service.impl.ChamberBranchServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L325-L334 incomingBranch=L965 if (!Boolean.TRUE.equals(expertApplyDescribe.getOnlyCompanyMember()))
```java
 325:     @Override
 326:     public Map<Integer, String> getByIds(List<Integer> branchIds) {
 327:         if (branchIds == null || branchIds.isEmpty()) {
 328:             return new HashMap<>(0);
 329:         }
 330:         ZPExample example = new ZPExample(TkChamberBranch.class);
 331:         example.or().andIn("id", branchIds);
 332:         return chamberBranchMapper.selectByExample(example).stream()
 333:                 .collect(Collectors.toMap(TkChamberBranch::getId, TkChamberBranch::getBranchName));
 334:     }
```

### [16] role=service depth=6 class=com.shy.db.service.impl.MemberJobQueryServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberJobQueryServiceImpl.java#L24-L30 incomingBranch=L965 if (!Boolean.TRUE.equals(expertApplyDescribe.getOnlyCompanyMember()))
```java
  24:     @Override
  25:     public Map<Integer, TKJob> getByIds(List<Integer> jobIds) {
  26:         if (jobIds == null || jobIds.isEmpty()) {
  27:             return Collections.emptyMap();
  28:         }
  29:         return jobService.getByIds(jobIds);
  30:     }
```

### [17] role=service depth=6 class=com.shy.db.service.impl.MemberQueryServiceImpl sig=isNotExpired(com.shy.db.entity.XhyMember) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L104-L107 incomingBranch=L82 if (CollUtil.isNotEmpty(memberInfos))
```java
 104:     @Override
 105:     public boolean isNotExpired(XhyMember member) {
 106:         return member != null && (member.getExpireTime() == null || member.getExpireTime().after(new Date()));
 107:     }
```

### [18] role=service depth=7 class=com.shy.db.service.impl.JobServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L840-L849 incomingBranch=L965 if (!Boolean.TRUE.equals(expertApplyDescribe.getOnlyCompanyMember()))
```java
 840:     @Override
 841:     public Map<Integer, TKJob> getByIds(List<Integer> jobIds) {
 842:         if (jobIds.isEmpty()) {
 843:             return new HashMap<>(0);
 844:         }
 845: 
 846:         ZPExample example = new ZPExample(TKJob.class);
 847:         example.or().andIn("id", jobIds).andEqualTo("deleted", 0);
 848:         return jobMapper.selectByExample(example).stream().collect(Collectors.toMap(TKJob::getId, e -> e));
 849:     }
```
