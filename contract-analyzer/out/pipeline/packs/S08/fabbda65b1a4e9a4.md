# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::fabbda65b1a4e9a4`
- routeId: `fabbda65b1a4e9a4`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/admin/home/statUserData`
- resolvedPath: `/admin/home/statUserData`
- controller: `AdminHomeController`
- handlerSignature: `com.shy.admin.controller.AdminHomeController#statUserData(java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminHomeController.java`
- handlerSummary: 统计用户数据
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | context | java.lang.Integer | False |  | tenant.shId |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_user
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.statUserDataList(shId,start,end) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L240 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyUserMapper.xml#L354-363
- #2 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.statUserData(shId,startDate,endDate) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L296 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyUserMapper.xml#L346-353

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
- 本接口共 0 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminHomeController sig=statUserData(java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminHomeController.java#L271-L288 incomingBranch=None
```java
 271:     @GetMapping("statUserData")
 272:     @Operation(summary = "统计用户数据")
 273:     public Object statUserData(@RequestShId Integer shId) {
 274:         //统计本月会员数
 275:         Integer monthUserNum = userService.statUserData(shId, DateUtils.getFirstDayMonth(), DateUtils.getDate("yyyy-MM-dd"));
 276:         Integer lastUserNum = userService.statUserData(shId, DateUtils.formatDate(DateUtils.addDay(new Date(), -29), "yyyy-MM-dd"), DateUtils.getDate("yyyy-MM-dd"));
 277:         Integer monthCompanyNum = companyService.statCompanyData(shId, DateUtils.getFirstDayMonth(), DateUtils.getDate("yyyy-MM-dd"));
 278:         Integer lastCompanyNum = companyService.statCompanyData(shId, DateUtils.formatDate(DateUtils.addDay(new Date(), -29), "yyyy-MM-dd"), DateUtils.getDate("yyyy-MM-dd"));
 279:         List<Map<String, Object>> list = MemberUserService.statUserDataList(shId, DateUtils.addDay(new Date(), -29), new Date());
 280:         Map<String, Object> map = new HashMap<>();
 281:         map.put("monthUserNum", monthUserNum);
 282:         map.put("lastUserNum", lastUserNum);
 283:         map.put("monthCompanyNum", monthCompanyNum);
 284:         map.put("lastCompanyNum", lastCompanyNum);
 285:         map.put("list", list);
 286:         map.put("datas", Lists.newArrayList("统计日期","个人","单位"));
 287:         return ResponseUtil.ok(map);
 288:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.UserServiceImpl sig=statUserData(java.lang.Integer,java.lang.String,java.lang.String) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L496-L499 incomingBranch=None
```java
 496:     @Override
 497:     public Integer statUserData(Integer shId, String startDate, String endDate) {
 498:         return userQueryService.statUserData(shId, startDate, endDate);
 499:     }
```

### [3] role=service depth=1 class=com.shy.db.service.impl.CompanyServiceImpl sig=statCompanyData(java.lang.Integer,java.lang.String,java.lang.String) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L158-L161 incomingBranch=None
```java
 158:     @Override
 159:     public Integer statCompanyData(Integer shId, String startDate, String endDate) {
 160:         return companyQueryService.statCompanyData(shId, startDate, endDate);
 161:     }
```

### [4] role=service depth=1 class=com.shy.db.service.impl.MemberUserServiceImpl sig=statUserDataList(java.lang.Integer,java.util.Date,java.util.Date) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L235-L263 incomingBranch=None
```java
 235:     @Override
 236:     public List<Map<String, Object>> statUserDataList(Integer shId, Date startDate, Date endDate) {
 237:         List<Map<String, Object>> result = new ArrayList<>();
 238:         String start = DateUtils.formatDate(startDate, "yyyy-MM-dd");
 239:         String end = DateUtils.formatDate(endDate, "yyyy-MM-dd");
 240:         List<Map<String, Object>> statUserList = userMapper.statUserDataList(shId, start, end);
 241:         Map<String, Object> userMap = new HashMap<>();
 242:         if (CommonUtil.collectionIsNotNull(statUserList)) {
 243:             for (Map<String, Object> map : statUserList) {
 244:                 userMap.put(map.get("statDate").toString(), map.get("num"));
 245:             }
 246:         }
 247:         List<Map<String, Object>> statCompanyList = companyQueryService.statCompanyDataList(shId, start, end);
 248:         Map<String, Object> companyMap = new HashMap<>();
 249:         if (CommonUtil.collectionIsNotNull(statCompanyList)) {
 250:             for (Map<String, Object> map : statCompanyList) {
 251:                 companyMap.put(map.get("statDate").toString(), map.get("num"));
 252:             }
 253:         }
 254:         for (int i = 0; i < 30; i++) {
 255:             String statDate = DateUtils.formatDate(DateUtils.addDay(startDate, i));
 256:             Map<String, Object> map = new HashMap<>();
 257:             map.put("统计日期", statDate);
 258:             map.put("个人", userMap.getOrDefault(statDate, 0));
 259:             map.put("单位", companyMap.getOrDefault(statDate, 0));
 260:             result.add(map);
 261:         }
 262:         return result;
 263:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.UserQueryServiceImpl sig=statUserData(java.lang.Integer,java.lang.String,java.lang.String) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L294-L297 incomingBranch=None
```java
 294:     @Override
 295:     public Integer statUserData(Integer shId, String startDate, String endDate) {
 296:         return userMapper.statUserData(shId, startDate, endDate);
 297:     }
```

### [6] role=service depth=2 class=com.shy.db.service.CompanyQueryService sig=statCompanyData(java.lang.Integer,java.lang.String,java.lang.String) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/CompanyQueryService.java#L60-L60 incomingBranch=None
```java
  60:     Integer statCompanyData(Integer shId, String startDate, String endDate);
```

### [7] role=service depth=2 class=com.shy.db.service.CompanyQueryService sig=statCompanyDataList(java.lang.Integer,java.lang.String,java.lang.String) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/CompanyQueryService.java#L58-L58 incomingBranch=None
```java
  58:     List<Map<String, Object>> statCompanyDataList(Integer shId, String startDate, String endDate);
```
