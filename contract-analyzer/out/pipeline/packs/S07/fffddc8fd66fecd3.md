# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::fffddc8fd66fecd3`
- routeId: `fffddc8fd66fecd3`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/activity_user/updateCheckTime`
- resolvedPath: `/admin/activity_user/updateCheckTime`
- controller: `AdminActivityUserController`
- handlerSignature: `com.shy.admin.controller.AdminActivityUserController#updateCheckTime(java.lang.Integer,java.lang.Long,java.util.Date,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityUserController.java`
- handlerSummary: 修改签到时间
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
  - [param.request-user] @RequestUser 当前登录用户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L20`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestUserResolver.java#L31-L70`、`xhy-common/src/main/java/com/shy/common/annotation/RequestUser.java#L14-L23`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | context | java.lang.Integer | False |  | tenant.shId |
| id | queryOrForm | java.lang.Long | True |  |  |
| checkTime | queryOrForm | java.util.Date | True |  |  |
| userId | context | java.lang.Long | False |  | auth.user |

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
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L600`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L600`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_check_record, xhy_sign_up_user
- tablesWritten: xhy_check_record, xhy_sign_up_user

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=signUpUserMapper.selectByPrimaryKeyWithTenant(id,shId) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L93 | via=dao-method-heuristic
- #2 | kind=write | sqlOp=DML | table=xhy_check_record | operation=checkRecordMapper.updateByPrimaryKeySelective(lastCheckRecord) | branch=L91 if (lastCheckRecord != null) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpCheckServiceImpl.java#L94 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #3 | kind=read | sqlOp=SELECT | table=xhy_check_record | operation=checkRecordMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpCheckServiceImpl.java#L166 | via=dao-method-heuristic
- #4 | kind=write | sqlOp=DML | table=xhy_sign_up_user | operation=signUpUserMapper.updateByPrimaryKeySelective(signUpUser) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserWriteSupport.java#L38 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L599 if (shId != null && signUpUserService.getByIdAndShId(id,shId) == null) | snippet=new ValidateException("报名信息不存在！") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L600

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.ActivityUserServiceImpl | method=updateCheckTime(java.lang.Long,java.util.Date,java.lang.Long,java.lang.Integer) | evidence=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L597

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_check_record ← operation=checkRecordMapper.updateByPrimaryKeySelective(lastCheckRecord) callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpCheckServiceImpl.java#L94；branch=L91 if (lastCheckRecord != null)
- 表 xhy_sign_up_user ← operation=signUpUserMapper.updateByPrimaryKeySelective(signUpUser) callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserWriteSupport.java#L38

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 1 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminActivityUserController sig=updateCheckTime(java.lang.Integer,java.lang.Long,java.util.Date,java.lang.Long) file=xhy-api/src/main/java/com/shy/admin/controller/AdminActivityUserController.java#L183-L188 incomingBranch=None
```java
 183:     @PostMapping("updateCheckTime")
 184:     @Operation(summary = "修改签到时间")
 185:     public Object updateCheckTime(@RequestShId Integer shId, @RequestParam Long id, @RequestParam Date checkTime, @RequestUser Long userId) {
 186:         activityUserService.updateCheckTime(id, checkTime, userId, shId);
 187:         return ResponseUtil.ok();
 188:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ActivityUserServiceImpl sig=updateCheckTime(java.lang.Long,java.util.Date,java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L596-L607 incomingBranch=None
```java
 596:     @Override
 597:     @Transactional(rollbackFor = Exception.class)
 598:     public void updateCheckTime(Long id, Date checkTime, Long userId, Integer shId) {
 599:         if (shId != null && signUpUserService.getByIdAndShId(id, shId) == null) {
 600:             throw new ValidateException("报名信息不存在！");
 601:         }
 602:         signUpUserService.updateLastCheckTime(id, checkTime);
 603:         XhySignUpUser user = new XhySignUpUser();
 604:         user.setCheckTime(checkTime);
 605:         user.setId(id);
 606:         signUpUserService.updateById(user);
 607:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.SignUpUserServiceImpl sig=getByIdAndShId(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L149-L152 incomingBranch=None
```java
 149:     @Override
 150:     public XhySignUpUser getByIdAndShId(Long signUserId, Integer shId) {
 151:         return signUpUserBasicService.getByIdAndShId(signUserId, shId);
 152:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.SignUpUserServiceImpl sig=updateLastCheckTime(java.lang.Long,java.util.Date) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L92-L95 incomingBranch=None
```java
  92:     @Override
  93:     public void updateLastCheckTime(Long id, Date checkTime) {
  94:         signUpCheckService.updateLastCheckTime(id, checkTime);
  95:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.SignUpUserServiceImpl sig=updateById(com.shy.db.entity.XhySignUpUser) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L124-L127 incomingBranch=None
```java
 124:     @Override
 125:     public Integer updateById(XhySignUpUser signUpUser) {
 126:         return signUpUserBasicService.updateById(signUpUser);
 127:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.SignUpUserBasicServiceImpl sig=getByIdAndShId(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L87-L94 incomingBranch=None
```java
  87:     @Override
  88:     public XhySignUpUser getByIdAndShId(Long id, Integer shId) {
  89:         if (id == null || shId == null) {
  90:             return null;
  91:         }
  92:         // 按 id + sh_id 查询，避免只凭 signUserId 改动其他协会报名人员
  93:         return signUpUserMapper.selectByPrimaryKeyWithTenant(id, shId);
  94:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.SignUpCheckServiceImpl sig=updateLastCheckTime(java.lang.Long,java.util.Date) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpCheckServiceImpl.java#L88-L96 incomingBranch=None
```java
  88:     @Override
  89:     public void updateLastCheckTime(Long id, Date checkTime) {
  90:         XhyCheckRecord lastCheckRecord = getLastCheckRecord(id);
  91:         if (lastCheckRecord != null) {
  92:             lastCheckRecord.setCreateTime(checkTime);
  93:             lastCheckRecord.setUpdateTime(new Date());
  94:             checkRecordMapper.updateByPrimaryKeySelective(lastCheckRecord);
  95:         }
  96:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.SignUpUserBasicServiceImpl sig=updateById(com.shy.db.entity.XhySignUpUser) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L174-L178 incomingBranch=None
```java
 174:     @Override
 175:     public Integer updateById(XhySignUpUser signUpUser) {
 176:         // 写实现下沉到 SignUpUserWriteSupport（对外签名不变）
 177:         return signUpUserWriteSupport.updateById(signUpUser);
 178:     }
```

### [9] role=service depth=4 class=com.shy.db.service.impl.SignUpCheckServiceImpl sig=getLastCheckRecord(java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpCheckServiceImpl.java#L161-L167 incomingBranch=None
```java
 161:     private XhyCheckRecord getLastCheckRecord(Long id) {
 162:         ZPExample example = new ZPExample(XhyCheckRecord.class);
 163:         example.and().andEqualTo("signUserId", id).andEqualTo("deleted", 0)
 164:                 .andEqualTo("type", CheckRecordTypeEnum.SIGN.getType());
 165:         example.setOrderByClause("create_time desc");
 166:         return checkRecordMapper.selectByExampleLimitOne(example);
 167:     }
```

### [10] role=component depth=4 class=com.shy.db.service.impl.SignUpUserWriteSupport sig=updateById(com.shy.db.entity.XhySignUpUser) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserWriteSupport.java#L32-L39 incomingBranch=None
```java
  32:     /**
  33:      * 更新报名人资料：补 updateTime 后按主键选择性更新，返回受影响行数
  34:      * （搬自 SignUpUserBasicServiceImpl#updateById）
  35:      */
  36:     public Integer updateById(XhySignUpUser signUpUser) {
  37:         signUpUser.setUpdateTime(new Date());
  38:         return signUpUserMapper.updateByPrimaryKeySelective(signUpUser);
  39:     }
```
