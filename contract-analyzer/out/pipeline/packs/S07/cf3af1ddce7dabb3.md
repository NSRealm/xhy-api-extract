# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::cf3af1ddce7dabb3`
- routeId: `cf3af1ddce7dabb3`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/admin/activitySettingTemplate/{id}`
- resolvedPath: `/admin/activitySettingTemplate/{id}`
- controller: `AdminActivitySettingTemplateController`
- handlerSignature: `com.shy.admin.controller.AdminActivitySettingTemplateController#detail(java.lang.Integer,java.lang.Integer,com.shy.common.auth.entity.XhyPrincipal)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminActivitySettingTemplateController.java`
- handlerSummary: 活动设置模板详情
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.login-info] @LoginInfo 完整登录主体 XhyPrincipal 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L21`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/LoginInfoResolver.java#L30-L57`、`xhy-common/src/main/java/com/shy/common/annotation/LoginInfo.java#L14-L18`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| id | path | java.lang.Integer | True |  |  |
| shId | context | java.lang.Integer | False |  | tenant.shId |
| principal | context | com.shy.common.auth.entity.XhyPrincipal | False |  | auth.loginInfo |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（4 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L575`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L576`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L578`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L575`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L576`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L578`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_activity_setting_template
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_activity_setting_template | operation=templateMapper.selectByExampleLimitOne(buildOwnedExample(id,shId)) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L577 | via=dao-method-heuristic

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.notNull | code=447 | status=200 | snippet=AssertUtils.notNull(id,"id") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L575
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.notNull | code=447 | status=200 | snippet=AssertUtils.notNull(shId,"shId") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L576
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(row == null,"模板不存在或无权查看") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L578
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L597 if (isBranchAdmin(principal)) | snippet=AssertUtils.error(!Integer.valueOf(ActivitySettingDefaults.BELONG_BRANCH).equals(row.getBelongType()),"模板不存在或无权查看") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L598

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
- 本接口共 0 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminActivitySettingTemplateController sig=detail(java.lang.Integer,java.lang.Integer,com.shy.common.auth.entity.XhyPrincipal) file=xhy-api/src/main/java/com/shy/admin/controller/AdminActivitySettingTemplateController.java#L53-L57 incomingBranch=None
```java
  53:     @GetMapping("/{id}")
  54:     @Operation(summary = "活动设置模板详情")
  55:     public Object detail(@PathVariable Integer id, @RequestShId Integer shId, @LoginInfo XhyPrincipal principal) {
  56:         return ResponseUtil.ok(activitySettingTemplateService.getDetail(id, shId, principal));
  57:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ActivitySettingTemplateServiceImpl sig=getDetail(java.lang.Integer,java.lang.Integer,com.shy.common.auth.entity.XhyPrincipal) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L94-L99 incomingBranch=None
```java
  94:     @Override
  95:     public ActivitySettingTemplateVo getDetail(Integer id, Integer shId, XhyPrincipal principal) {
  96:         XhyActivitySettingTemplate row = getOwned(id, shId);
  97:         assertCanView(row, principal);
  98:         return toDetailVo(row);
  99:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ActivitySettingTemplateServiceImpl sig=getOwned(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L574-L580 incomingBranch=None
```java
 574:     private XhyActivitySettingTemplate getOwned(Integer id, Integer shId) {
 575:         AssertUtils.notNull(id, "id");
 576:         AssertUtils.notNull(shId, "shId");
 577:         XhyActivitySettingTemplate row = templateMapper.selectByExampleLimitOne(buildOwnedExample(id, shId));
 578:         AssertUtils.error(row == null, "模板不存在或无权查看");
 579:         return row;
 580:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.ActivitySettingTemplateServiceImpl sig=assertCanView(com.shy.db.entity.XhyActivitySettingTemplate,com.shy.common.auth.entity.XhyPrincipal) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L596-L601 incomingBranch=None
```java
 596:     private void assertCanView(XhyActivitySettingTemplate row, XhyPrincipal principal) {
 597:         if (isBranchAdmin(principal)) {
 598:             AssertUtils.error(!Integer.valueOf(ActivitySettingDefaults.BELONG_BRANCH).equals(row.getBelongType()),
 599:                     "模板不存在或无权查看");
 600:         }
 601:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.ActivitySettingTemplateServiceImpl sig=toDetailVo(com.shy.db.entity.XhyActivitySettingTemplate) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L679-L685 incomingBranch=None
```java
 679:     private ActivitySettingTemplateVo toDetailVo(XhyActivitySettingTemplate row) {
 680:         ActivitySettingTemplateVo vo = toListVo(row);
 681:         vo.setFormId(row.getFormId());
 682:         vo.setSettings(parseSettings(row.getSettings()));
 683:         vo.setSourceActivityId(row.getSourceActivityId());
 684:         return vo;
 685:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.ActivitySettingTemplateServiceImpl sig=buildOwnedExample(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L590-L594 incomingBranch=None
```java
 590:     private ZPExample buildOwnedExample(Integer id, Integer shId) {
 591:         ZPExample example = new ZPExample(XhyActivitySettingTemplate.class);
 592:         example.and().andEqualTo("id", id).andEqualTo("shId", shId).andEqualTo("deleted", false);
 593:         return example;
 594:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.ActivitySettingTemplateServiceImpl sig=isBranchAdmin(com.shy.common.auth.entity.XhyPrincipal) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L624-L627 incomingBranch=None
```java
 624:     private boolean isBranchAdmin(XhyPrincipal principal) {
 625:         Integer adminBranch = principal == null ? null : principal.getAdminBranch();
 626:         return adminBranch != null && adminBranch != 0;
 627:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.ActivitySettingTemplateServiceImpl sig=toListVo(com.shy.db.entity.XhyActivitySettingTemplate) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L669-L677 incomingBranch=None
```java
 669:     private ActivitySettingTemplateVo toListVo(XhyActivitySettingTemplate row) {
 670:         ActivitySettingTemplateVo vo = new ActivitySettingTemplateVo();
 671:         vo.setId(row.getId());
 672:         vo.setName(row.getName());
 673:         vo.setBelongType(row.getBelongType());
 674:         vo.setActivityType(row.getActivityType());
 675:         vo.setUpdateTime(row.getUpdateTime());
 676:         return vo;
 677:     }
```

### [9] role=service depth=3 class=com.shy.db.service.impl.ActivitySettingTemplateServiceImpl sig=parseSettings(java.lang.String) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L687-L692 incomingBranch=None
```java
 687:     private JSONObject parseSettings(String json) {
 688:         if (CommonUtil.isBlank(json)) {
 689:             return sanitizeSettings(null);
 690:         }
 691:         return sanitizeSettings(JSON.parseObject(json));
 692:     }
```

### [10] role=service depth=4 class=com.shy.db.service.impl.ActivitySettingTemplateServiceImpl sig=sanitizeSettings(com.alibaba.fastjson.JSONObject) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L553-L572 incomingBranch=L688 if (CommonUtil.isBlank(json))
```java
 553:     /** 保存/回显共用：平台默认打底，只 overlay 白名单字段 */
 554:     private JSONObject sanitizeSettings(JSONObject incoming) {
 555:         JSONObject settings = ActivitySettingDefaults.buildSettings();
 556:         ActivitySettingDefaults.overlaySettings(settings, incoming);
 557:         if (incoming == null || !incoming.containsKey("certAwardCondition")) {
 558:             settings.put("certAwardCondition", Boolean.TRUE.equals(settings.getBoolean("needSignCredit")) ? 3 : 1);
 559:         }
 560:         Integer certAwardCondition = settings.getInteger("certAwardCondition");
 561:         if (certAwardCondition == null || (certAwardCondition != 0 && certAwardCondition != 1 && certAwardCondition != 3)) {
 562:             certAwardCondition = 1;
 563:         }
 564:         if (certAwardCondition == 3 && !Integer.valueOf(1).equals(settings.getInteger("needSign"))) {
 565:             certAwardCondition = 1;
 566:         }
 567:         settings.put("certAwardCondition", certAwardCondition);
 568:         settings.put("needSignCredit", certAwardCondition == 3);
 569:         settings.remove("attendScene");
 570:         normalizePaySetWxPay(settings);
 571:         return settings;
 572:     }
```

### [11] role=other depth=5 class=com.shy.db.support.ActivitySettingDefaults sig=buildSettings() file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/support/ActivitySettingDefaults.java#L43-L103 incomingBranch=L688 if (CommonUtil.isBlank(json))
```java
  43:     public static JSONObject buildSettings() {
  44:         JSONObject settings = new JSONObject(true);
  45:         settings.put("needAudit", NEED_AUDIT);
  46:         settings.put("canCancel", false);
  47:         settings.put("canMultiRegister", true);
  48:         settings.put("canImportRegister", true);
  49:         settings.put("multiRegisterLimit", null);
  50:         // 本人报名默认开启：多数活动由本人报名，避免创建后再手动打开
  51:         settings.put("canSelfRegister", true);
  52:         settings.put("canCompanyRegister", false);
  53:         settings.put("companyAuditRequired", false);
  54:         settings.put("canCodeBuy", false);
  55:         settings.put("liveAudit", false);
  56:         settings.put("needRegistration", 1);
  57:         settings.put("needSign", 1);
  58:         settings.put("signType", 1);
  59:         settings.put("payAfterAudit", false);
  60:         settings.put("openDiscount", true);
  61:         // 任职折扣为新增能力，平台默认关闭：存量活动/模板不受影响，需显式开启
  62:         settings.put("offerDiscount", false);
  63:         settings.put("groupDiscountEnable", false);
  64:         settings.put("groupDiscountNum", 3);
  65:         settings.put("groupDiscount", 10);
  66:         settings.put("groupPreferType", 1);
  67:         settings.put("publicStatus", true);
  68:         settings.put("registrationNum", null);
  69:         settings.put("showUserNum", true);
  70:         settings.put("pointRuleId", null);
  71:         settings.put("note", "");
  72:         settings.put("disclaimer", "");
  73:         settings.put("registrationNotice", "");
  74:         settings.put("cancelNotice", "");
  75:         settings.put("blacklistTag", null);
  76:         settings.put("signWithCode", false);
  77:         settings.put("handSigned", 0);
  78:         settings.put("gps", 0);
  79:         settings.put("checkOutGps", 0);
  80:         settings.put("checkRange", 100);
  81:         settings.put("checkRepeat", true);
  82:         // 签到打卡为新增能力，平台默认关闭：存量活动/模板不受影响，需显式开启
  83:         settings.put("checkIn", false);
  84:         settings.put("needSignCredit", false);
  85:         settings.put("certAwardCondition", 1);
  86:         settings.put("relateType", 1);
  87:         settings.put("signUpCardConfig", buildPassCard());
  88:         settings.put("showAgenda", true);
  89:         settings.put("searchRegisterEnable", false);
  90:         settings.put("forbidComment", 1);
  91:         settings.put("showRegisters", false);
  92:         settings.put("showRegistersType", false);
  93:         settings.put("allowDonate", 0);
  94:         settings.put("memberServiceId", null);
  95:         settings.put("memberServiceBtnText", "");
  96:         settings.put("expertShow", false);
  97:         settings.put("feeRemark", "");
  98:         // 报名缴费时段（每天 HH:mm）：默认不限制，只有显式配置才落快照
  99:         settings.put("regPayStartTime", null);
 100:         settings.put("regPayEndTime", null);
 101:         settings.put("paySet", buildPaySet());
 102:         return settings;
 103:     }
```

### [12] role=other depth=5 class=com.shy.db.support.ActivitySettingDefaults sig=overlaySettings(com.alibaba.fastjson.JSONObject,com.alibaba.fastjson.JSONObject) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/support/ActivitySettingDefaults.java#L129-L148 incomingBranch=L688 if (CommonUtil.isBlank(json))
```java
 129:     /**
 130:      * 用入参覆盖平台默认：只认默认里有的顶层 key，paySet/通行证再按白名单叠，避免把无关字段写进快照。
 131:      */
 132:     public static void overlaySettings(JSONObject base, JSONObject incoming) {
 133:         if (base == null || incoming == null) {
 134:             return;
 135:         }
 136:         for (String key : new ArrayList<>(base.keySet())) {
 137:             if (!incoming.containsKey(key)) {
 138:                 continue;
 139:             }
 140:             if ("paySet".equals(key)) {
 141:                 overlayPaySet(base.getJSONObject("paySet"), asJsonObject(incoming.get("paySet")));
 142:             } else if ("signUpCardConfig".equals(key)) {
 143:                 overlayPassCard(base.getJSONObject("signUpCardConfig"), asJsonObject(incoming.get("signUpCardConfig")));
 144:             } else {
 145:                 base.put(key, incoming.get(key));
 146:             }
 147:         }
 148:     }
```

### [13] role=service depth=5 class=com.shy.db.service.impl.ActivitySettingTemplateServiceImpl sig=normalizePaySetWxPay(com.alibaba.fastjson.JSONObject) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L540-L551 incomingBranch=L688 if (CommonUtil.isBlank(json))
```java
 540:     /** 已带 wxPay 则保留（明确关闭为 false）；缺省时按是否绑了账户推断 */
 541:     private void normalizePaySetWxPay(JSONObject settings) {
 542:         if (settings == null) {
 543:             return;
 544:         }
 545:         JSONObject paySet = settings.getJSONObject("paySet");
 546:         if (paySet == null || paySet.get("wxPay") != null) {
 547:             return;
 548:         }
 549:         Integer accountId = paySet.getInteger("payAccountId");
 550:         paySet.put("wxPay", accountId != null && accountId != -1);
 551:     }
```

### [14] role=other depth=6 class=com.shy.db.support.ActivitySettingDefaults sig=buildPassCard() file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/support/ActivitySettingDefaults.java#L121-L127 incomingBranch=L688 if (CommonUtil.isBlank(json))
```java
 121:     public static JSONObject buildPassCard() {
 122:         JSONObject card = new JSONObject(true);
 123:         card.put("themeColor", "");
 124:         card.put("showJob", true);
 125:         card.put("showExpireTime", false);
 126:         return card;
 127:     }
```

### [15] role=other depth=6 class=com.shy.db.support.ActivitySettingDefaults sig=buildPaySet() file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/support/ActivitySettingDefaults.java#L105-L119 incomingBranch=L688 if (CommonUtil.isBlank(json))
```java
 105:     public static JSONObject buildPaySet() {
 106:         JSONObject paySet = new JSONObject(true);
 107:         // -1 表示尚未绑定微信商户；创建时若协会已开通商户会改成具体账户 id
 108:         paySet.put("payAccountId", -1);
 109:         paySet.put("wxPay", true);
 110:         paySet.put("canInvoice", CAN_INVOICE_ALL);
 111:         paySet.put("offlinePay", true);
 112:         paySet.put("livePay", false);
 113:         paySet.put("enableSpecialTicket", false);
 114:         paySet.put("allowDeferPay", false);
 115:         paySet.put("invoiceName", "");
 116:         paySet.put("companyDiscount", null);
 117:         paySet.put("companyDiscountCompanies", "");
 118:         return paySet;
 119:     }
```

### [16] role=other depth=6 class=com.shy.db.support.ActivitySettingDefaults sig=overlayPaySet(com.alibaba.fastjson.JSONObject,com.alibaba.fastjson.JSONObject) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/support/ActivitySettingDefaults.java#L150-L166 incomingBranch=L140 if ("paySet".equals(key))
```java
 150:     /** 旧快照缺新支付字段时保留平台默认，再叠快照里的白名单字段 */
 151:     public static void overlayPaySet(JSONObject target, JSONObject snapshot) {
 152:         if (target == null || snapshot == null) {
 153:             return;
 154:         }
 155:         for (String key : PAY_SET_KEYS) {
 156:             if (!snapshot.containsKey(key)) {
 157:                 continue;
 158:             }
 159:             if ("invoiceName".equals(key)) {
 160:                 // tags 可能存成数组；统一走 InvoiceNameUtils，避免套用活动时丢掉
 161:                 target.put(key, InvoiceNameUtils.normalizeInvoiceName(snapshot.get(key)));
 162:                 continue;
 163:             }
 164:             target.put(key, snapshot.get(key));
 165:         }
 166:     }
```

### [17] role=other depth=6 class=com.shy.db.support.ActivitySettingDefaults sig=asJsonObject(java.lang.Object) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/support/ActivitySettingDefaults.java#L179-L192 incomingBranch=L140 if ("paySet".equals(key))
```java
 179:     private static JSONObject asJsonObject(Object value) {
 180:         if (value instanceof JSONObject) {
 181:             return (JSONObject) value;
 182:         }
 183:         // Jackson 把 Fastjson JSONObject 当 Map 反序列化时，嵌套 paySet 经常是 LinkedHashMap
 184:         if (value instanceof Map) {
 185:             Object json = JSON.toJSON(value);
 186:             return json instanceof JSONObject ? (JSONObject) json : null;
 187:         }
 188:         if (value instanceof String) {
 189:             return JSON.parseObject((String) value);
 190:         }
 191:         return null;
 192:     }
```

### [18] role=other depth=6 class=com.shy.db.support.ActivitySettingDefaults sig=overlayPassCard(com.alibaba.fastjson.JSONObject,com.alibaba.fastjson.JSONObject) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/support/ActivitySettingDefaults.java#L168-L177 incomingBranch=L142 if ("signUpCardConfig".equals(key))
```java
 168:     private static void overlayPassCard(JSONObject target, JSONObject snapshot) {
 169:         if (target == null || snapshot == null) {
 170:             return;
 171:         }
 172:         for (String key : PASS_CARD_KEYS) {
 173:             if (snapshot.containsKey(key)) {
 174:                 target.put(key, snapshot.get(key));
 175:             }
 176:         }
 177:     }
```

### [19] role=other depth=7 class=com.shy.db.pay.util.InvoiceNameUtils sig=normalizeInvoiceName(java.lang.Object) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/util/InvoiceNameUtils.java#L43-L64 incomingBranch=L159 if ("invoiceName".equals(key))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=other depth=8 class=com.shy.db.pay.util.InvoiceNameUtils sig=normalizeInvoiceName(java.lang.String) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/util/InvoiceNameUtils.java#L38-L41 incomingBranch=L50 if (value instanceof Collection)
```java
  38:     public static String normalizeInvoiceName(String invoiceName) {
  39:         List<String> names = splitInvoiceNames(invoiceName);
  40:         return names.isEmpty() ? "" : String.join(",", names);
  41:     }
```

### [21] role=other depth=9 class=com.shy.db.pay.util.InvoiceNameUtils sig=splitInvoiceNames(java.lang.String) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/util/InvoiceNameUtils.java#L27-L36 incomingBranch=L50 if (value instanceof Collection)
```java
  27:     public static List<String> splitInvoiceNames(String invoiceName) {
  28:         if (StringUtils.isBlank(invoiceName)) {
  29:             return Collections.emptyList();
  30:         }
  31:         return Arrays.stream(invoiceName.split(","))
  32:                 .map(String::trim)
  33:                 .filter(StringUtils::isNotBlank)
  34:                 .distinct()
  35:                 .collect(Collectors.toList());
  36:     }
```
