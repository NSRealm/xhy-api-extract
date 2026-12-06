# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::db0bcc8e72aaf599`
- routeId: `db0bcc8e72aaf599`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/${minaCp.name}/wx/signUp/activityExpertInvoiceContext`
- resolvedPath: `/mina/wx/signUp/activityExpertInvoiceContext`
- controller: `WxActivityExpertInvoiceController`
- handlerSignature: `com.shy.wx.controller.WxActivityExpertInvoiceController#activityExpertInvoiceContext(java.lang.Integer,java.lang.Long,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxActivityExpertInvoiceController.java`
- handlerSummary: 获取活动专家劳务代开确认信息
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
| xh_id | query | java.lang.Integer | True |  |  |
| id | query | java.lang.Long | True |  |  |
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
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L111`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L117`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L120`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_invoice_agency, xhy_sign_up_expert, xhy_sign_up_info, xhy_user, zp_expert_info
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_sign_up_expert | operation=signUpExpertMapper.selectByIdForUpdate(signUpExpertId) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L114 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpExpertMapper.xml#L54-78
- #2 | kind=read | sqlOp=SELECT | table=xhy_sign_up_expert | operation=signUpExpertMapper.selectByPrimaryKey(signUpExpertId) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L115 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #3 | kind=read | sqlOp=SELECT | table=xhy_invoice_agency | operation=invoiceAgencyMapper.selectByPrimaryKey(signUpExpert.getInvoiceAgencyId()) | branch=L141 if (signUpExpert.getInvoiceAgencyId() != null) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L142 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #4 | kind=read | sqlOp=SELECT | table=xhy_invoice_agency | operation=invoiceAgencyMapper.selectBySignUpExpertId(signUpExpert.getId()) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L148 | xmlEvidence=xhy-biz/xhy-biz-order/src/main/resources/com/shy/db/dao/XhyInvoiceAgencyMapper.xml#L31-36
- #5 | kind=read | sqlOp=SELECT | table=xhy_sign_up_info | operation=signUpInfoMapper.selectByPrimaryKey(id) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L61 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #6 | kind=read | sqlOp=SELECT | table=zp_expert_info | operation=expertInfoMapper.selectByPrimaryKey(id) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L111 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #7 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L110 if (shId == null || userId == null || signUpExpertId == null) | snippet=new BizException("参数错误") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L111
- #2 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L116 if (signUpExpert == null || Boolean.TRUE.equals(signUpExpert.getDeleted())) | snippet=new BizException("未找到活动专家记录") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L117
- #3 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L119 if (!Objects.equals(signUpExpert.getShId(),shId)) | snippet=new BizException("无权限访问该活动专家记录") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L120
- #4 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L123 if (expertInfo == null || !Objects.equals(expertInfo.getUserId(),userId)) | snippet=new BizException("无权限访问该活动专家记录") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L124
- #5 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L127 if (signUpInfo == null || !Objects.equals(signUpInfo.getShId(),shId)) | snippet=new BizException("未找到活动报名配置") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L128
- #6 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L130 if (!Boolean.TRUE.equals(signUpExpert.getSignStatus())) | snippet=new BizException("请先提交专家表单") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L131
- #7 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L134 if (user == null || !Objects.equals(user.getShId(),shId)) | snippet=new BizException("未找到专家用户信息") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L135
- #8 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L143 if (linked == null) | snippet=new BizException("劳务代开记录关联异常，请联系秘书处") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L144
- #9 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L178 if (!Boolean.TRUE.equals(signUpInfo.getExpertInvoiceEnabled())) | snippet=new BizException("当前活动无需申请劳务发票代开") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L179
- #10 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L152 if (Boolean.TRUE.equals(agency.getDeleted())) | snippet=new BizException("劳务代开记录已删除，请联系秘书处处理") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L153
- #11 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L155 if (!Objects.equals(agency.getShId(),access.signUpExpert.getShId()) || !Objects.equals(agency.getUserId(...) | snippet=new BizException("劳务代开记录关联异常，请联系秘书处") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L159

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
- 0, 426, 443, 445

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxActivityExpertInvoiceController sig=activityExpertInvoiceContext(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-api/src/main/java/com/shy/wx/controller/WxActivityExpertInvoiceController.java#L25-L31 incomingBranch=None
```java
  25:     @GetMapping("activityExpertInvoiceContext")
  26:     @Operation(summary = "获取活动专家劳务代开确认信息")
  27:     public Object activityExpertInvoiceContext(@RequestParam(name = "xh_id") Integer shId,
  28:                                                @RequestParam Long id,
  29:                                                @RequestUser Long userId) {
  30:         return ResponseUtil.ok(activityExpertInvoiceService.getContext(shId, userId, id));
  31:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ActivityExpertInvoiceServiceImpl sig=getContext(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L47-L57 incomingBranch=None
```java
  47:     @Override
  48:     public ActivityExpertInvoiceContextVo getContext(Integer shId, Long userId, Long signUpExpertId) {
  49:         InvoiceAccess access = loadAndAssertAccess(shId, userId, signUpExpertId, false);
  50:         XhyInvoiceAgency existing = findExistingAgency(access.signUpExpert);
  51:         if (existing == null) {
  52:             assertInvoiceRequired(access.signUpInfo);
  53:         } else {
  54:             assertExistingAgencyUsable(existing, access);
  55:         }
  56:         return buildContext(access, existing);
  57:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ActivityExpertInvoiceServiceImpl sig=loadAndAssertAccess(java.lang.Integer,java.lang.Long,java.lang.Long,boolean) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L109-L138 incomingBranch=None
```java
 109:     private InvoiceAccess loadAndAssertAccess(Integer shId, Long userId, Long signUpExpertId, boolean forUpdate) {
 110:         if (shId == null || userId == null || signUpExpertId == null) {
 111:             throw new BizException("参数错误");
 112:         }
 113:         XhySignUpExpert signUpExpert = forUpdate
 114:                 ? signUpExpertMapper.selectByIdForUpdate(signUpExpertId)
 115:                 : signUpExpertMapper.selectByPrimaryKey(signUpExpertId);
 116:         if (signUpExpert == null || Boolean.TRUE.equals(signUpExpert.getDeleted())) {
 117:             throw new BizException("未找到活动专家记录");
 118:         }
 119:         if (!Objects.equals(signUpExpert.getShId(), shId)) {
 120:             throw new BizException("无权限访问该活动专家记录");
 121:         }
 122:         ZpExpertInfo expertInfo = expertService.getExpertById(signUpExpert.getExpertId());
 123:         if (expertInfo == null || !Objects.equals(expertInfo.getUserId(), userId)) {
 124:             throw new BizException("无权限访问该活动专家记录");
 125:         }
 126:         XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(signUpExpert.getSuId());
 127:         if (signUpInfo == null || !Objects.equals(signUpInfo.getShId(), shId)) {
 128:             throw new BizException("未找到活动报名配置");
 129:         }
 130:         if (!Boolean.TRUE.equals(signUpExpert.getSignStatus())) {
 131:             throw new BizException("请先提交专家表单");
 132:         }
 133:         XhyUser user = userService.getById(userId);
 134:         if (user == null || !Objects.equals(user.getShId(), shId)) {
 135:             throw new BizException("未找到专家用户信息");
 136:         }
 137:         return new InvoiceAccess(signUpExpert, signUpInfo, userId);
 138:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.ActivityExpertInvoiceServiceImpl sig=findExistingAgency(com.shy.db.entity.XhySignUpExpert) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L140-L149 incomingBranch=None
```java
 140:     private XhyInvoiceAgency findExistingAgency(XhySignUpExpert signUpExpert) {
 141:         if (signUpExpert.getInvoiceAgencyId() != null) {
 142:             XhyInvoiceAgency linked = invoiceAgencyMapper.selectByPrimaryKey(signUpExpert.getInvoiceAgencyId());
 143:             if (linked == null) {
 144:                 throw new BizException("劳务代开记录关联异常，请联系秘书处");
 145:             }
 146:             return linked;
 147:         }
 148:         return invoiceAgencyMapper.selectBySignUpExpertId(signUpExpert.getId());
 149:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.ActivityExpertInvoiceServiceImpl sig=assertInvoiceRequired(com.shy.db.entity.XhySignUpInfo) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L177-L181 incomingBranch=L51 if (existing == null)
```java
 177:     private void assertInvoiceRequired(XhySignUpInfo signUpInfo) {
 178:         if (!Boolean.TRUE.equals(signUpInfo.getExpertInvoiceEnabled())) {
 179:             throw new BizException("当前活动无需申请劳务发票代开");
 180:         }
 181:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.ActivityExpertInvoiceServiceImpl sig=assertExistingAgencyUsable(com.shy.db.entity.XhyInvoiceAgency,com.shy.db.service.impl.ActivityExpertInvoiceServiceImpl.InvoiceAccess) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L151-L161 incomingBranch=L51 else !(existing == null)
```java
 151:     private void assertExistingAgencyUsable(XhyInvoiceAgency agency, InvoiceAccess access) {
 152:         if (Boolean.TRUE.equals(agency.getDeleted())) {
 153:             throw new BizException("劳务代开记录已删除，请联系秘书处处理");
 154:         }
 155:         if (!Objects.equals(agency.getShId(), access.signUpExpert.getShId())
 156:                 || !Objects.equals(agency.getUserId(), access.userId)
 157:                 || (agency.getSignUpExpertId() != null
 158:                 && !Objects.equals(agency.getSignUpExpertId(), access.signUpExpert.getId()))) {
 159:             throw new BizException("劳务代开记录关联异常，请联系秘书处");
 160:         }
 161:     }
```

### [7] role=service depth=2 class=com.shy.db.service.impl.ActivityExpertInvoiceServiceImpl sig=buildContext(com.shy.db.service.impl.ActivityExpertInvoiceServiceImpl.InvoiceAccess,com.shy.db.entity.XhyInvoiceAgency) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L183-L192 incomingBranch=None
```java
 183:     private ActivityExpertInvoiceContextVo buildContext(InvoiceAccess access, XhyInvoiceAgency agency) {
 184:         ActivityExpertInvoiceContextVo context = new ActivityExpertInvoiceContextVo();
 185:         context.setId(access.signUpExpert.getId());
 186:         context.setActivityName(access.signUpInfo.getTitle());
 187:         context.setProjectItem(access.signUpExpert.getLaborFeeItem());
 188:         context.setAmount(access.signUpExpert.getLaborAmount());
 189:         context.setInvoiceAgencyId(agency == null ? null : agency.getId());
 190:         context.setCreated(agency != null);
 191:         return context;
 192:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.ExpertServiceImpl sig=getExpertById(java.lang.Long) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertServiceImpl.java#L291-L294 incomingBranch=None
```java
 291:     @Override
 292:     public ZpExpertInfo getExpertById(Long id) {
 293:         return expertCoreService.getExpertById(id);
 294:     }
```

### [9] role=service depth=3 class=com.shy.db.service.impl.SignUpInfoServiceImpl sig=getSignUpInfoById(java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L59-L62 incomingBranch=None
```java
  59:     @Override
  60:     public XhySignUpInfo getSignUpInfoById(Long id) {
  61:         return signUpInfoMapper.selectByPrimaryKey(id);
  62:     }
```

### [10] role=service depth=3 class=com.shy.db.service.impl.UserServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116 incomingBranch=None
```java
 113:     @Override
 114:     public XhyUser getById(Long userId) {
 115:         return userQueryService.getById(userId);
 116:     }
```

### [11] role=service depth=4 class=com.shy.db.service.impl.ExpertCoreServiceImpl sig=getExpertById(java.lang.Long) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L109-L112 incomingBranch=None
```java
 109:     @Override
 110:     public ZpExpertInfo getExpertById(Long id) {
 111:         return expertInfoMapper.selectByPrimaryKey(id);
 112:     }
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
