# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::d010fe5e0ec0dfdb`
- routeId: `d010fe5e0ec0dfdb`
- service: `xhy-api`
- complexity: `BRANCHED`
- methods: POST
- declaredPath: `/minaAdmin/home/process_user_birthday`
- resolvedPath: `/minaAdmin/home/process_user_birthday`
- controller: `MinaHomeController`
- handlerSignature: `com.shy.minaAdmin.controller.MinaHomeController#updateUserBirthdayProcessed(java.lang.Integer,java.lang.Long,java.lang.String)`
- handlerFile: `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaHomeController.java`
- handlerSummary: 
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [ratelimit.global-ip-uri] 全局 IP+URI 频控与官网关闭开关过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L45-L48`、`xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L33-L179`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L66`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L181`
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | queryOrForm | java.lang.Integer | True |  |  |
| userId | queryOrForm | java.lang.Long | True |  |  |
| note | queryOrForm | java.lang.String | False |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: zp_user_birthday
- tablesWritten: zp_user_birthday

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=DML | table=zp_user_birthday | operation=userBirthdayMapper.insertSelective(birthday) | branch=L396 if (birthday == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserBirthDayServiceImpl.java#L404 | via=InsertSelectiveMapper.insertSelective
- #2 | kind=write | sqlOp=DML | table=zp_user_birthday | operation=userBirthdayMapper.updateByPrimaryKeySelective(birthday) | branch=L396 else !(birthday == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserBirthDayServiceImpl.java#L408 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #3 | kind=read | sqlOp=SELECT | table=zp_user_birthday | operation=userBirthdayMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserBirthDayServiceImpl.java#L415 | via=dao-method-heuristic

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
- 表 zp_user_birthday ← operation=userBirthdayMapper.insertSelective(birthday) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserBirthDayServiceImpl.java#L404；branch=L396 if (birthday == null)
- 表 zp_user_birthday ← operation=userBirthdayMapper.updateByPrimaryKeySelective(birthday) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserBirthDayServiceImpl.java#L408；branch=L396 else !(birthday == null)

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 2 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 443, 445

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.minaAdmin.controller.MinaHomeController sig=updateUserBirthdayProcessed(java.lang.Integer,java.lang.Long,java.lang.String) file=xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaHomeController.java#L120-L124 incomingBranch=None
```java
 120:     @PostMapping("/process_user_birthday")
 121:     public Object updateUserBirthdayProcessed(@RequestParam Integer shId, @RequestParam Long userId, String note) {
 122:         userBirthDayService.processBirthday(shId, userId, note);
 123:         return ResponseUtil.ok();
 124:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.UserBirthDayServiceImpl sig=processBirthday(java.lang.Integer,java.lang.Long,java.lang.String) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserBirthDayServiceImpl.java#L393-L410 incomingBranch=None
```java
 393:     @Override
 394:     public void processBirthday(Integer shId, Long userId, String note) {
 395:         ZpUserBirthday birthday = getProcessByUserId(userId);
 396:         if (birthday == null) {
 397:             birthday = new ZpUserBirthday();
 398:             birthday.setShId(shId);
 399:             birthday.setCreateTime(new Date());
 400:             birthday.setNote(note);
 401:             birthday.setUserId(userId);
 402:             birthday.setUpdateTime(new Date());
 403:             birthday.setProcessed(1);
 404:             userBirthdayMapper.insertSelective(birthday);
 405:         } else {
 406:             birthday.setNote(note);
 407:             birthday.setUpdateTime(new Date());
 408:             userBirthdayMapper.updateByPrimaryKeySelective(birthday);
 409:         }
 410:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.UserBirthDayServiceImpl sig=getProcessByUserId(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserBirthDayServiceImpl.java#L412-L416 incomingBranch=None
```java
 412:     private ZpUserBirthday getProcessByUserId(Long userId) {
 413:         ZPExample example = new ZPExample(ZpUserBirthday.class);
 414:         example.or().andEqualTo("userId", userId).andBetween("createTime", DateUtil.beginOfYear(new Date()), DateUtil.endOfYear(new Date()));
 415:         return userBirthdayMapper.selectByExampleLimitOne(example);
 416:     }
```
