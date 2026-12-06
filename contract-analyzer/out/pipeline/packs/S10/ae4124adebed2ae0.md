# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::ae4124adebed2ae0`
- routeId: `ae4124adebed2ae0`
- service: `xhy-api`
- complexity: `BRANCHED`
- methods: POST
- declaredPath: `/admin/signUp/updateFee`
- resolvedPath: `/admin/signUp/updateFee`
- controller: `AdminSignUpController`
- handlerSignature: `com.shy.admin.controller.AdminSignUpController#updateFee(java.lang.Integer,com.shy.db.entity.XhySignUpFee)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminSignUpController.java`
- handlerSummary: 编辑报名费用
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | context | java.lang.Integer | False |  | tenant.shId |
| fee | modelAttribute | com.shy.db.entity.XhySignUpFee | False |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 3 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（3 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeWriteSupport.java#L63`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeWriteSupport.java#L101`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeWriteSupport.java#L110`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeWriteSupport.java#L63`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeWriteSupport.java#L101`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeWriteSupport.java#L110`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_sign_up_fee, xhy_sign_up_info
- tablesWritten: xhy_sign_up_fee

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_sign_up_fee | operation=feeMapper.selectByPrimaryKeyWithTenant(fee.getId(),fee.getShId()) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeWriteSupport.java#L64 | via=dao-method-heuristic
- #2 | kind=write | sqlOp=DML | table=xhy_sign_up_fee | operation=feeMapper.updateByPrimaryKeySelective(fee) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeWriteSupport.java#L69 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #3 | kind=read | sqlOp=SELECT | table=xhy_sign_up_info | operation=signUpInfoMapper.selectByPrimaryKey(id) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpInfoQuerySupport.java#L28 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(fee.getId() == null || fee.getShId() == null || feeMapper.selectByPrimaryKeyWithTenant(fee.getId(),fee.getShId()) == null,"未找到费用信息！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeWriteSupport.java#L63
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L100 if (fee.getGroupFee() != null) | snippet=AssertUtils.error(fee.getGroupFee().compareTo(BigDecimal.ZERO) < 0,"票种团购价不能小于0") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeWriteSupport.java#L101
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L108 if (signUpInfo != null && Boolean.TRUE.equals(signUpInfo.getGroupDiscountEnable()) && Objects.equals(sig...) | snippet=AssertUtils.error(fee.getGroupFee() == null,"开启团购价格后，票种团购价不能为空") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeWriteSupport.java#L110

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_sign_up_fee ← operation=feeMapper.updateByPrimaryKeySelective(fee) callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeWriteSupport.java#L69

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 0 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminSignUpController sig=updateFee(java.lang.Integer,com.shy.db.entity.XhySignUpFee) file=xhy-api/src/main/java/com/shy/admin/controller/AdminSignUpController.java#L140-L146 incomingBranch=None
```java
 140:     @PostMapping("updateFee")
 141:     @Operation(summary = "编辑报名费用")
 142:     public Object updateFee(@RequestShId Integer shId, @Validated(Valid.Update.class) XhySignUpFee fee) {
 143:         fee.setShId(shId);
 144:         signUpInfoService.updateFee(fee);
 145:         return ResponseUtil.ok();
 146:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.SignUpInfoServiceImpl sig=updateFee(com.shy.db.entity.XhySignUpFee) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L393-L396 incomingBranch=None
```java
 393:     @Override
 394:     public void updateFee(XhySignUpFee fee) {
 395:         signUpFeeWriteSupport.updateFee(fee);
 396:     }
```

### [3] role=component depth=2 class=com.shy.db.service.impl.SignUpFeeWriteSupport sig=updateFee(com.shy.db.entity.XhySignUpFee) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeWriteSupport.java#L57-L70 incomingBranch=None
```java
  57:     /**
  58:      * 编辑票种：团购价归一 + 时间/上线状态处理 + 选择性更新
  59:      * （搬自 SignUpFeeServiceImpl#updateFee）
  60:      */
  61:     public void updateFee(XhySignUpFee fee) {
  62:         // 先按 id + sh_id 确认费用归属，防止用其他协会的 feeId 改票种
  63:         AssertUtils.error(fee.getId() == null || fee.getShId() == null
  64:                 || feeMapper.selectByPrimaryKeyWithTenant(fee.getId(), fee.getShId()) == null, "未找到费用信息！");
  65:         normalizeTicketGroupFee(fee);
  66:         fee.setUpdateTime(new Date());
  67:         // 上下线走 updateFeeOnline，避免编辑票种时误改上线状态（兼容老控制台入参）
  68:         fee.setOnline(null);
  69:         feeMapper.updateByPrimaryKeySelective(fee);
  70:     }
```

### [4] role=component depth=3 class=com.shy.db.service.impl.SignUpFeeWriteSupport sig=normalizeTicketGroupFee(com.shy.db.entity.XhySignUpFee) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeWriteSupport.java#L90-L112 incomingBranch=None
```java
  90:     /**
  91:      * 团购价归一与校验（搬自 SignUpFeeServiceImpl#normalizeTicketGroupFee，逐字照搬）
  92:      */
  93:     private void normalizeTicketGroupFee(XhySignUpFee fee) {
  94:         if (fee == null || !Objects.equals(fee.getFeeType(), 0)) {
  95:             if (fee != null && !Objects.equals(fee.getFeeType(), 0)) {
  96:                 fee.setGroupFee(null);
  97:             }
  98:             return;
  99:         }
 100:         if (fee.getGroupFee() != null) {
 101:             AssertUtils.error(fee.getGroupFee().compareTo(BigDecimal.ZERO) < 0, "票种团购价不能小于0");
 102:         }
 103:         if (fee.getSuId() == null) {
 104:             return;
 105:         }
 106:         // 配置校验不看人数，只要开启了团购价格模式就要求票种团购价必填
 107:         XhySignUpInfo signUpInfo = signUpInfoQuerySupport.getSignUpInfoById(fee.getSuId());
 108:         if (signUpInfo != null && Boolean.TRUE.equals(signUpInfo.getGroupDiscountEnable())
 109:                 && Objects.equals(signUpInfo.getGroupPreferType(), 2)) {
 110:             AssertUtils.error(fee.getGroupFee() == null, "开启团购价格后，票种团购价不能为空");
 111:         }
 112:     }
```

### [5] role=component depth=4 class=com.shy.db.service.support.SignUpInfoQuerySupport sig=getSignUpInfoById(java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpInfoQuerySupport.java#L24-L29 incomingBranch=None
```java
  24:     /**
  25:      * 按 id 取报名活动信息（与原 SignUpInfoService.getSignUpInfoById 等价）
  26:      */
  27:     public XhySignUpInfo getSignUpInfoById(Long id) {
  28:         return signUpInfoMapper.selectByPrimaryKey(id);
  29:     }
```
