# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::e3fe9ccf04bcd4a4`
- routeId: `e3fe9ccf04bcd4a4`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/${minaCp.name}/wx/signUp/activityExpertContractContext`
- resolvedPath: `/mina/wx/signUp/activityExpertContractContext`
- controller: `WxActivityExpertContractController`
- handlerSignature: `com.shy.wx.controller.WxActivityExpertContractController#activityExpertContractContext(java.lang.Integer,java.lang.Long,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxActivityExpertContractController.java`
- handlerSummary: 获取活动专家劳务合同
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
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L143`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L149`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L152`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_labor_contract_template, xhy_sign_up_expert, xhy_sign_up_info, xhy_user, zp_expert_info
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_sign_up_expert | operation=signUpExpertMapper.selectByIdForUpdate(signUpExpertId) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L146 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpExpertMapper.xml#L54-78
- #2 | kind=read | sqlOp=SELECT | table=xhy_sign_up_expert | operation=signUpExpertMapper.selectByPrimaryKey(signUpExpertId) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L147 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #3 | kind=read | sqlOp=SELECT | table=xhy_sign_up_info | operation=signUpInfoMapper.selectByPrimaryKey(id) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L61 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #4 | kind=read | sqlOp=SELECT | table=zp_expert_info | operation=expertInfoMapper.selectByPrimaryKey(id) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L111 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #5 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #6 | kind=read | sqlOp=SELECT | table=xhy_labor_contract_template | operation=laborContractTemplateMapper.selectByExampleLimitOne(example) | branch=L178 else !(signed) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/LaborContractTemplateServiceImpl.java#L49 | via=dao-method-heuristic

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L142 if (shId == null || userId == null || signUpExpertId == null) | snippet=new BizException("参数错误") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L143
- #2 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L148 if (signUpExpert == null || Boolean.TRUE.equals(signUpExpert.getDeleted())) | snippet=new BizException("未找到活动专家记录") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L149
- #3 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L151 if (!Objects.equals(signUpExpert.getShId(),shId)) | snippet=new BizException("无权限访问该活动专家记录") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L152
- #4 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L156 if (expertInfo == null || !Objects.equals(expertInfo.getUserId(),userId)) | snippet=new BizException("无权限访问该活动专家记录") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L157
- #5 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L160 if (signUpInfo == null || !Objects.equals(signUpInfo.getShId(),shId)) | snippet=new BizException("未找到活动报名配置") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L161
- #6 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L163 if (!Boolean.TRUE.equals(signUpExpert.getSignStatus())) | snippet=new BizException("请先提交专家表单") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L164
- #7 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L167 if (user == null || !Objects.equals(user.getShId(),shId)) | snippet=new BizException("未找到专家用户信息") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L168
- #8 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L207 if (!Boolean.TRUE.equals(signUpInfo.getExpertContractEnabled())) | snippet=new BizException("当前活动无需签署劳务合同") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L208
- #9 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L214 if (template == null || !Boolean.TRUE.equals(template.getEnabled()) || StringUtils.isBlank(template.getC...) | snippet=new BizException("协会尚未配置可用的劳务合同模板") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L215
- #10 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L44 if (shId == null) | snippet=new BizException("协会ID不能为空") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/LaborContractTemplateServiceImpl.java#L45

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

### [1] role=controller depth=0 class=com.shy.wx.controller.WxActivityExpertContractController sig=activityExpertContractContext(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-api/src/main/java/com/shy/wx/controller/WxActivityExpertContractController.java#L25-L31 incomingBranch=None
```java
  25:     @GetMapping("activityExpertContractContext")
  26:     @Operation(summary = "获取活动专家劳务合同")
  27:     public Object activityExpertContractContext(@RequestParam(name = "xh_id") Integer shId,
  28:                                                 @RequestParam Long id,
  29:                                                 @RequestUser Long userId) {
  30:         return ResponseUtil.ok(activityExpertContractService.getContext(shId, userId, id));
  31:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ActivityExpertContractServiceImpl sig=getContext(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L84-L88 incomingBranch=None
```java
  84:     @Override
  85:     public ActivityExpertContractContextVo getContext(Integer shId, Long userId, Long signUpExpertId) {
  86:         ContractAccess access = loadAndAssertAccess(shId, userId, signUpExpertId, false);
  87:         return buildContext(access);
  88:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ActivityExpertContractServiceImpl sig=loadAndAssertAccess(java.lang.Integer,java.lang.Long,java.lang.Long,boolean) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L141-L171 incomingBranch=None
```java
 141:     private ContractAccess loadAndAssertAccess(Integer shId, Long userId, Long signUpExpertId, boolean forUpdate) {
 142:         if (shId == null || userId == null || signUpExpertId == null) {
 143:             throw new BizException("参数错误");
 144:         }
 145:         XhySignUpExpert signUpExpert = forUpdate
 146:                 ? signUpExpertMapper.selectByIdForUpdate(signUpExpertId)
 147:                 : signUpExpertMapper.selectByPrimaryKey(signUpExpertId);
 148:         if (signUpExpert == null || Boolean.TRUE.equals(signUpExpert.getDeleted())) {
 149:             throw new BizException("未找到活动专家记录");
 150:         }
 151:         if (!Objects.equals(signUpExpert.getShId(), shId)) {
 152:             throw new BizException("无权限访问该活动专家记录");
 153:         }
 154: 
 155:         ZpExpertInfo expertInfo = expertService.getExpertById(signUpExpert.getExpertId());
 156:         if (expertInfo == null || !Objects.equals(expertInfo.getUserId(), userId)) {
 157:             throw new BizException("无权限访问该活动专家记录");
 158:         }
 159:         XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(signUpExpert.getSuId());
 160:         if (signUpInfo == null || !Objects.equals(signUpInfo.getShId(), shId)) {
 161:             throw new BizException("未找到活动报名配置");
 162:         }
 163:         if (!Boolean.TRUE.equals(signUpExpert.getSignStatus())) {
 164:             throw new BizException("请先提交专家表单");
 165:         }
 166:         XhyUser user = userService.getById(userId);
 167:         if (user == null || !Objects.equals(user.getShId(), shId)) {
 168:             throw new BizException("未找到专家用户信息");
 169:         }
 170:         return new ContractAccess(signUpExpert, signUpInfo, user);
 171:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.ActivityExpertContractServiceImpl sig=buildContext(com.shy.db.service.impl.ActivityExpertContractServiceImpl.ContractAccess) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L173-L204 incomingBranch=None
```java
 173:     private ActivityExpertContractContextVo buildContext(ContractAccess access) {
 174:         XhySignUpExpert signUpExpert = access.signUpExpert;
 175:         boolean signed = StringUtils.isNotBlank(signUpExpert.getSignedContractUrl());
 176:         String content;
 177:         String backgroundUrl;
 178:         if (signed) {
 179:             content = signUpExpert.getContractContent();
 180:             backgroundUrl = signUpExpert.getContractBackgroundUrl();
 181:         } else {
 182:             assertContractRequired(access.signUpInfo);
 183:             XhyLaborContractTemplate template = getEnabledTemplate(signUpExpert.getShId());
 184:             content = resolveTemplateContent(template.getContent(), access);
 185:             backgroundUrl = template.getBackgroundUrl();
 186:         }
 187: 
 188:         ActivityExpertContractContextVo context = new ActivityExpertContractContextVo();
 189:         context.setId(signUpExpert.getId());
 190:         context.setActivityName(access.signUpInfo.getTitle());
 191:         context.setFeeName(signUpExpert.getLaborFeeItem());
 192:         context.setExpertTask(signUpExpert.getExpertTask());
 193:         context.setUsername(access.user.getUsername());
 194:         context.setAmount(signUpExpert.getLaborAmount());
 195:         context.setBackgroundUrl(backgroundUrl);
 196:         context.setContent(content);
 197:         context.setSigned(signed);
 198:         context.setExpertInvoiceEnabled(Boolean.TRUE.equals(access.signUpInfo.getExpertInvoiceEnabled()));
 199:         context.setSignatureUrl(signUpExpert.getSignatureUrl());
 200:         context.setSignedContractUrl(signUpExpert.getSignedContractUrl());
 201:         context.setSignedContractHash(signUpExpert.getSignedContractHash());
 202:         context.setSignedTime(signUpExpert.getContractSignedTime());
 203:         return context;
 204:     }
```

### [5] role=service depth=3 class=com.shy.db.service.impl.ExpertServiceImpl sig=getExpertById(java.lang.Long) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertServiceImpl.java#L291-L294 incomingBranch=None
```java
 291:     @Override
 292:     public ZpExpertInfo getExpertById(Long id) {
 293:         return expertCoreService.getExpertById(id);
 294:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.SignUpInfoServiceImpl sig=getSignUpInfoById(java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L59-L62 incomingBranch=None
```java
  59:     @Override
  60:     public XhySignUpInfo getSignUpInfoById(Long id) {
  61:         return signUpInfoMapper.selectByPrimaryKey(id);
  62:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.UserServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116 incomingBranch=None
```java
 113:     @Override
 114:     public XhyUser getById(Long userId) {
 115:         return userQueryService.getById(userId);
 116:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.ActivityExpertContractServiceImpl sig=assertContractRequired(com.shy.db.entity.XhySignUpInfo) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L206-L210 incomingBranch=L178 else !(signed)
```java
 206:     private void assertContractRequired(XhySignUpInfo signUpInfo) {
 207:         if (!Boolean.TRUE.equals(signUpInfo.getExpertContractEnabled())) {
 208:             throw new BizException("当前活动无需签署劳务合同");
 209:         }
 210:     }
```

### [9] role=service depth=3 class=com.shy.db.service.impl.ActivityExpertContractServiceImpl sig=getEnabledTemplate(java.lang.Integer) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L212-L218 incomingBranch=L178 else !(signed)
```java
 212:     private XhyLaborContractTemplate getEnabledTemplate(Integer shId) {
 213:         XhyLaborContractTemplate template = laborContractTemplateService.getByShId(shId);
 214:         if (template == null || !Boolean.TRUE.equals(template.getEnabled()) || StringUtils.isBlank(template.getContent())) {
 215:             throw new BizException("协会尚未配置可用的劳务合同模板");
 216:         }
 217:         return template;
 218:     }
```

### [10] role=service depth=3 class=com.shy.db.service.impl.ActivityExpertContractServiceImpl sig=resolveTemplateContent(java.lang.String,com.shy.db.service.impl.ActivityExpertContractServiceImpl.ContractAccess) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L220-L238 incomingBranch=L178 else !(signed)
```java
 220:     private String resolveTemplateContent(String templateContent, ContractAccess access) {
 221:         Map<String, String> variables = new HashMap<>();
 222:         variables.put("#{activityName}", StringUtils.defaultString(access.signUpInfo.getTitle()));
 223:         variables.put("#{feeName}", StringUtils.defaultString(access.signUpExpert.getLaborFeeItem()));
 224:         variables.put("#{expertTask}", StringUtils.defaultString(access.signUpExpert.getExpertTask()));
 225:         variables.put("#{username}", StringUtils.defaultString(access.user.getUsername()));
 226:         variables.put("#{amount}", formatAmount(access.signUpExpert.getLaborAmount()));
 227:         variables.put("#{actualAmount}", formatAmount(access.signUpExpert.getActualAmount()));
 228: 
 229:         Document document = Jsoup.parseBodyFragment(templateContent);
 230:         for (TextNode textNode : collectTextNodes(document)) {
 231:             String text = textNode.getWholeText();
 232:             for (Map.Entry<String, String> entry : variables.entrySet()) {
 233:                 text = text.replace(entry.getKey(), entry.getValue());
 234:             }
 235:             textNode.text(text);
 236:         }
 237:         return document.body().html();
 238:     }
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

### [13] role=service depth=4 class=com.shy.db.service.impl.LaborContractTemplateServiceImpl sig=getByShId(java.lang.Integer) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/LaborContractTemplateServiceImpl.java#L42-L50 incomingBranch=L178 else !(signed)
```java
  42:     @Override
  43:     public XhyLaborContractTemplate getByShId(Integer shId) {
  44:         if (shId == null) {
  45:             throw new BizException("协会ID不能为空");
  46:         }
  47:         ZPExample example = new ZPExample(XhyLaborContractTemplate.class);
  48:         example.and().andEqualTo("shId", shId).andEqualTo("deleted", false);
  49:         return laborContractTemplateMapper.selectByExampleLimitOne(example);
  50:     }
```

### [14] role=service depth=4 class=com.shy.db.service.impl.ActivityExpertContractServiceImpl sig=formatAmount(java.math.BigDecimal) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L252-L254 incomingBranch=L178 else !(signed)
```java
 252:     private String formatAmount(BigDecimal amount) {
 253:         return amount == null ? "" : amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
 254:     }
```

### [15] role=service depth=4 class=com.shy.db.service.impl.ActivityExpertContractServiceImpl sig=collectTextNodes(org.jsoup.nodes.Element) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertContractServiceImpl.java#L240-L250 incomingBranch=L178 else !(signed)
```java
 240:     private List<TextNode> collectTextNodes(Element root) {
 241:         List<TextNode> result = new ArrayList<>();
 242:         for (org.jsoup.nodes.Node child : root.childNodes()) {
 243:             if (child instanceof TextNode) {
 244:                 result.add((TextNode) child);
 245:             } else if (child instanceof Element) {
 246:                 result.addAll(collectTextNodes((Element) child));
 247:             }
 248:         }
 249:         return result;
 250:     }
```
