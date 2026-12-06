# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::fbdfe36c0cc7f560`
- routeId: `fbdfe36c0cc7f560`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/admin/home/statTodayData`
- resolvedPath: `/admin/home/statTodayData`
- controller: `AdminHomeController`
- handlerSignature: `com.shy.admin.controller.AdminHomeController#statTodayData(java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminHomeController.java`
- handlerSummary: 今日统计数据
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
- tablesRead: xhy_member, xhy_sign_up_user, xhy_user, zp_login, zp_pay_notify, zp_statistics_report_temporary
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_login | operation=loginMapper.statLoginData(shId,startDate,endDate) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginServiceImpl.java#L303 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/ZpLoginMapper.xml#L19-23
- #2 | kind=read | sqlOp=SELECT | table=zp_pay_notify | operation=payNotifyMapper.statFeeData(shId,startDate,endDate,payType) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1405 | xmlEvidence=xhy-biz/xhy-biz-order/src/main/resources/com/shy/db/dao/TkPayNotifyMapper.xml#L189-203 | dynamicTags=if
- #3 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.statMemberData(shId,startDate,endDate) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberStatServiceImpl.java#L131 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1365-1372
- #4 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.statUserData(shId,startDate,endDate) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L296 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyUserMapper.xml#L346-353
- #5 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=signUpUserMapper.statSignUpData(shId,startDate,endDate) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L746 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L1090-1094
- #6 | kind=read | sqlOp=SELECT | table=zp_statistics_report_temporary | operation=statisticsReportTemporaryMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/StatisticsReportServiceImpl.java#L141 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
（无业务异常）

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=hget | snippet=redisUtil.hget(Constants.STATISTICS_REPORT + shId,String.valueOf(StatisticsReportTypeEnum.ARTICLE_VIEW.getType())) | branch=L179 if (isCoverToday(endDate)) | evidence=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/StatisticsReportServiceImpl.java#L245
- ev#2 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForHash | snippet=redisTemplate.opsForHash() | branch=L179 if (isCoverToday(endDate)) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L227
- ev#3 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L179 if (isCoverToday(endDate)) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L229
- ev#4 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L179 if (isCoverToday(endDate)) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L229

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

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminHomeController sig=statTodayData(java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminHomeController.java#L230-L253 incomingBranch=None
```java
 230:     @GetMapping("statTodayData")
 231:     @Operation(summary = "今日统计数据")
 232:     public Object statTodayData(@RequestShId Integer shId) {
 233:         StatBoardDataVo statBoardDataVo = new StatBoardDataVo();
 234:         String statDate = DateUtils.getDate("yyyy-MM-dd");
 235:         Integer memberNum = memberService.statMemberData(shId, statDate, statDate);
 236:         Integer userNum = userService.statUserData(shId, statDate, statDate);
 237:         Integer companyNum = companyService.statCompanyData(shId, statDate, statDate);
 238:         Integer activeNum = loginService.statLoginData(shId, statDate, statDate);
 239:         Integer signUpNum = signUpUserService.statSignUpData(shId, statDate, statDate);
 240:         BigDecimal totalFee = payNotifyService.statFeeData(shId, statDate, statDate, null);
 241:         BigDecimal minaPayFee = payNotifyService.statFeeData(shId, statDate, statDate, PayTypeEnum.MINA_PAY.getPayType());
 242:         // 文章阅读量改查临时报表(type=3) + 当天 Redis，口径为文章阅读次数
 243:         Long articleInteractiveNum = statisticsReportService.getArticleViewTotal(shId, statDate, statDate);
 244:         statBoardDataVo.setMemberNum(memberNum);
 245:         statBoardDataVo.setUserNum(userNum);
 246:         statBoardDataVo.setCompanyNum(companyNum);
 247:         statBoardDataVo.setActiveNum(activeNum);
 248:         statBoardDataVo.setTotalFee(totalFee);
 249:         statBoardDataVo.setMinaPayFee(minaPayFee);
 250:         statBoardDataVo.setSignUpNum(signUpNum);
 251:         statBoardDataVo.setArticleInteractiveNum(articleInteractiveNum);
 252:         return ResponseUtil.ok(statBoardDataVo);
 253:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.MemberServiceImpl sig=statMemberData(java.lang.Integer,java.lang.String,java.lang.String) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L575-L578 incomingBranch=None
```java
 575:     @Override
 576:     public Integer statMemberData(Integer shId, String startDate, String endDate) {
 577:         return memberStatService.statMemberData(shId, startDate, endDate);
 578:     }
```

### [3] role=service depth=1 class=com.shy.db.service.impl.UserServiceImpl sig=statUserData(java.lang.Integer,java.lang.String,java.lang.String) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L496-L499 incomingBranch=None
```java
 496:     @Override
 497:     public Integer statUserData(Integer shId, String startDate, String endDate) {
 498:         return userQueryService.statUserData(shId, startDate, endDate);
 499:     }
```

### [4] role=service depth=1 class=com.shy.db.service.impl.CompanyServiceImpl sig=statCompanyData(java.lang.Integer,java.lang.String,java.lang.String) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L158-L161 incomingBranch=None
```java
 158:     @Override
 159:     public Integer statCompanyData(Integer shId, String startDate, String endDate) {
 160:         return companyQueryService.statCompanyData(shId, startDate, endDate);
 161:     }
```

### [5] role=service depth=1 class=com.shy.db.service.impl.LoginServiceImpl sig=statLoginData(java.lang.Integer,java.lang.String,java.lang.String) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginServiceImpl.java#L301-L304 incomingBranch=None
```java
 301:     @Override
 302:     public Integer statLoginData(Integer shId, String startDate, String endDate) {
 303:         return loginMapper.statLoginData(shId, startDate, endDate);
 304:     }
```

### [6] role=service depth=1 class=com.shy.db.service.impl.SignUpUserServiceImpl sig=statSignUpData(java.lang.Integer,java.lang.String,java.lang.String) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L363-L366 incomingBranch=None
```java
 363:     @Override
 364:     public Integer statSignUpData(Integer shId, String startDate, String endDate) {
 365:         return signUpUserBasicService.statSignUpData(shId, startDate, endDate);
 366:     }
```

### [7] role=service depth=1 class=com.shy.db.service.impl.PayNotifyServiceImpl sig=statFeeData(java.lang.Integer,java.lang.String,java.lang.String,java.lang.Integer) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1403-L1406 incomingBranch=None
```java
1403:     @Override
1404:     public BigDecimal statFeeData(Integer shId, String startDate, String endDate, Integer payType) {
1405:         return payNotifyMapper.statFeeData(shId, startDate, endDate, payType);
1406:     }
```

### [8] role=service depth=1 class=com.shy.db.service.impl.StatisticsReportServiceImpl sig=getArticleViewTotal(java.lang.Integer,java.lang.String,java.lang.String) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/StatisticsReportServiceImpl.java#L175-L183 incomingBranch=None
```java
 175:     @Override
 176:     public Long getArticleViewTotal(Integer shId, String startDate, String endDate) {
 177:         long total = sumArticleView(shId, startDate, endDate);
 178:         // 区间覆盖今天时叠加 Redis 中尚未落库的当天累计（StatTask 次日 04:00 才落库）
 179:         if (isCoverToday(endDate)) {
 180:             total += currentArticleView(shId);
 181:         }
 182:         return total;
 183:     }
```

### [9] role=service depth=2 class=com.shy.db.service.impl.MemberStatServiceImpl sig=statMemberData(java.lang.Integer,java.lang.String,java.lang.String) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberStatServiceImpl.java#L129-L132 incomingBranch=None
```java
 129:     @Override
 130:     public Integer statMemberData(Integer shId, String startDate, String endDate) {
 131:         return memberMapper.statMemberData(shId, startDate, endDate);
 132:     }
```

### [10] role=service depth=2 class=com.shy.db.service.impl.UserQueryServiceImpl sig=statUserData(java.lang.Integer,java.lang.String,java.lang.String) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L294-L297 incomingBranch=None
```java
 294:     @Override
 295:     public Integer statUserData(Integer shId, String startDate, String endDate) {
 296:         return userMapper.statUserData(shId, startDate, endDate);
 297:     }
```

### [11] role=service depth=2 class=com.shy.db.service.CompanyQueryService sig=statCompanyData(java.lang.Integer,java.lang.String,java.lang.String) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/CompanyQueryService.java#L60-L60 incomingBranch=None
```java
  60:     Integer statCompanyData(Integer shId, String startDate, String endDate);
```

### [12] role=service depth=2 class=com.shy.db.service.impl.SignUpUserBasicServiceImpl sig=statSignUpData(java.lang.Integer,java.lang.String,java.lang.String) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L744-L747 incomingBranch=None
```java
 744:     @Override
 745:     public Integer statSignUpData(Integer shId, String startDate, String endDate) {
 746:         return signUpUserMapper.statSignUpData(shId, startDate, endDate);
 747:     }
```

### [13] role=service depth=2 class=com.shy.db.service.impl.StatisticsReportServiceImpl sig=sumArticleView(java.lang.Integer,java.lang.String,java.lang.String) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/StatisticsReportServiceImpl.java#L219-L228 incomingBranch=None
```java
 219:     /**
 220:      * 表中区间合计：同一 shId + type + 日期若存在多行，按 SUM(count) 累加，不取单条
 221:      */
 222:     private long sumArticleView(Integer shId, String startDate, String endDate) {
 223:         long total = 0L;
 224:         for (ZpStatisticsReportTemporary temporary : selectArticleViewByTime(shId, startDate, endDate)) {
 225:             total += countOf(temporary);
 226:         }
 227:         return total;
 228:     }
```

### [14] role=service depth=2 class=com.shy.db.service.impl.StatisticsReportServiceImpl sig=isCoverToday(java.lang.String) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/StatisticsReportServiceImpl.java#L234-L239 incomingBranch=None
```java
 234:     /**
 235:      * endDate 是否覆盖今天（覆盖时才需要叠加 Redis 中的当天数据）
 236:      */
 237:     private boolean isCoverToday(String endDate) {
 238:         return !DateUtil.beginOfDay(DateUtil.parse(endDate)).isBefore(DateUtil.beginOfDay(new Date()));
 239:     }
```

### [15] role=service depth=2 class=com.shy.db.service.impl.StatisticsReportServiceImpl sig=currentArticleView(java.lang.Integer) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/StatisticsReportServiceImpl.java#L241-L248 incomingBranch=L179 if (isCoverToday(endDate))
```java
 241:     /**
 242:      * Redis 中尚未落库的当天文章阅读累计
 243:      */
 244:     private long currentArticleView(Integer shId) {
 245:         Object value = redisUtil.hget(Constants.STATISTICS_REPORT + shId,
 246:                 String.valueOf(StatisticsReportTypeEnum.ARTICLE_VIEW.getType()));
 247:         return value instanceof Number ? ((Number) value).longValue() : 0L;
 248:     }
```

### [16] role=service depth=3 class=com.shy.db.service.impl.StatisticsReportServiceImpl sig=selectArticleViewByTime(java.lang.Integer,java.lang.String,java.lang.String) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/StatisticsReportServiceImpl.java#L211-L217 incomingBranch=None
```java
 211:     /**
 212:      * 查询区间内的文章阅读临时报表记录
 213:      */
 214:     private List<ZpStatisticsReportTemporary> selectArticleViewByTime(Integer shId, String startDate, String endDate) {
 215:         return getDataByTime(shId, DateUtil.beginOfDay(DateUtil.parse(startDate)),
 216:                 DateUtil.endOfDay(DateUtil.parse(endDate)), StatisticsReportTypeEnum.ARTICLE_VIEW.getType());
 217:     }
```

### [17] role=service depth=3 class=com.shy.db.service.impl.StatisticsReportServiceImpl sig=countOf(com.shy.db.entity.ZpStatisticsReportTemporary) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/StatisticsReportServiceImpl.java#L230-L232 incomingBranch=None
```java
 230:     private long countOf(ZpStatisticsReportTemporary temporary) {
 231:         return temporary.getCount() == null ? 0L : temporary.getCount();
 232:     }
```

### [18] role=other depth=3 class=com.shy.common.util.RedisUtil sig=hget(java.lang.String,java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L218-L231 incomingBranch=L179 if (isCoverToday(endDate))
```java
 218:     /**
 219:      * HashGet
 220:      *
 221:      * @param key  键 不能为null
 222:      * @param item 项 不能为null
 223:      * @return 值
 224:      */
 225:     public Object hget(String key, String item) {
 226:         try {
 227:             return redisTemplate.opsForHash().get(key, item);
 228:         } finally {
 229:             RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory());
 230:         }
 231:     }
```

### [19] role=service depth=4 class=com.shy.db.service.impl.StatisticsReportServiceImpl sig=getDataByTime(java.lang.Integer,cn.hutool.core.date.DateTime,cn.hutool.core.date.DateTime,java.lang.Integer) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/StatisticsReportServiceImpl.java#L138-L142 incomingBranch=None
```java
 138:     private List<ZpStatisticsReportTemporary> getDataByTime(Integer shId, DateTime start, DateTime end, Integer type) {
 139:         ZPExample example = new ZPExample(ZpStatisticsReportTemporary.class);
 140:         example.or().andEqualTo("shId", shId).andBetween("createTime", start, end).andEqualTo("type", type);
 141:         return statisticsReportTemporaryMapper.selectByExample(example);
 142:     }
```
