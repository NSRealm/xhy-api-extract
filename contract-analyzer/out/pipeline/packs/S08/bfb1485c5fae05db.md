# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::bfb1485c5fae05db`
- routeId: `bfb1485c5fae05db`
- service: `xhy-api`
- complexity: `BRANCHED`
- methods: GET
- declaredPath: `/admin/home/getReportListByTime`
- resolvedPath: `/admin/home/getReportListByTime`
- controller: `AdminHomeController`
- handlerSignature: `com.shy.admin.controller.AdminHomeController#getReportListByTime(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminHomeController.java`
- handlerSummary: 获取统计数据
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | context | java.lang.Integer | False |  | tenant.shId |
| year | query | java.lang.Integer | False |  |  |
| month | query | java.lang.Integer | False |  |  |
| type | query | java.lang.Integer | False | 1 |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 3 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: zp_statistics_report_temporary
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_statistics_report_temporary | operation=statisticsReportTemporaryMapper.selectByExample(example) | branch=L76 if (year == null) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/StatisticsReportServiceImpl.java#L141 | via=SelectByExampleMapper.selectByExample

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
- 本接口共 1 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 445

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminHomeController sig=getReportListByTime(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminHomeController.java#L173-L179 incomingBranch=None
```java
 173:     @GetMapping("/getReportListByTime")
 174:     @Operation(summary = "获取统计数据")
 175:     public Object getReportListByTime(@RequestShId Integer shId, Integer year, Integer month,
 176:                                       @RequestParam(defaultValue = "1") Integer type) {
 177:         List<ZpStatisticsReportTemporary> list = statisticsReportService.getStatisticsReportByTime(shId, year, month, type);
 178:         return ResponseUtil.ok(list);
 179:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.StatisticsReportServiceImpl sig=getStatisticsReportByTime(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/StatisticsReportServiceImpl.java#L73-L120 incomingBranch=None
```java
  73:     @Override
  74:     public List<ZpStatisticsReportTemporary> getStatisticsReportByTime(Integer shId, Integer year, Integer month, Integer type) {
  75:         LinkedList<ZpStatisticsReportTemporary> result = new LinkedList<>();
  76:         if (year == null) {
  77:             int curYear = DateUtil.year(new Date());
  78:             while (true) {
  79:                 DateTime time = DateUtil.parse(curYear + "-01-01");
  80:                 DateTime start = DateUtil.beginOfYear(time);
  81:                 DateTime end = DateUtil.endOfYear(time);
  82:                 List<ZpStatisticsReportTemporary> temporaryList = getDataByTime(shId, start, end, type);
  83:                 if (temporaryList.isEmpty()) {
  84:                     break;
  85:                 }
  86:                 ZpStatisticsReportTemporary item = assembleItem(shId, temporaryList, curYear + "", start, end);
  87:                 result.addFirst(item);
  88:                 curYear--;
  89:             }
  90:         } else if (month == null) {
  91:             DateTime time = DateUtil.parse(year + "-01-01");
  92:             DateTime start = DateUtil.beginOfYear(time);
  93:             DateTime end = DateUtil.endOfYear(time);
  94:             List<ZpStatisticsReportTemporary> temporaryList = getDataByTime(shId, start, end, type);
  95: 
  96:             for (int monthNo = 1; monthNo < 13; monthNo++) {
  97:                 DateTime dateTime = DateUtil.parse(year + "-" + monthNo + "-01");
  98:                 DateTime monthStart = DateUtil.beginOfMonth(dateTime);
  99:                 DateTime monthEnd = DateUtil.endOfMonth(dateTime);
 100:                 String dateNo = year + "-" + (monthNo < 10 ? "0" + monthNo : monthNo);
 101:                 ZpStatisticsReportTemporary item = assembleItem(shId, temporaryList, dateNo, monthStart, monthEnd);
 102:                 result.add(item);
 103:             }
 104:         } else {
 105:             DateTime dateTime = DateUtil.parse(year + "-" + month + "-01");
 106:             int monthLen = DateUtil.lengthOfMonth(month, DateUtil.isLeapYear(year));
 107:             DateTime start = DateUtil.beginOfMonth(dateTime);
 108:             DateTime end = DateUtil.endOfMonth(dateTime);
 109:             List<ZpStatisticsReportTemporary> temporaryList = getDataByTime(shId, start, end, type);
 110:             for (int dayNo = 1; dayNo < monthLen + 1; dayNo++) {
 111:                 DateTime day = DateUtil.parse(year + "-" + month + "-" + dayNo);
 112:                 DateTime dayStart = DateUtil.beginOfDay(day);
 113:                 DateTime dayEnd = DateUtil.endOfDay(day);
 114:                 String dateNo = (month < 10 ? "0" + month : month) + "-" + (dayNo < 10 ? "0" + dayNo : dayNo);
 115:                 ZpStatisticsReportTemporary item = assembleItem(shId, temporaryList, dateNo, dayStart, dayEnd);
 116:                 result.add(item);
 117:             }
 118:         }
 119:         return result;
 120:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.StatisticsReportServiceImpl sig=getDataByTime(java.lang.Integer,cn.hutool.core.date.DateTime,cn.hutool.core.date.DateTime,java.lang.Integer) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/StatisticsReportServiceImpl.java#L138-L142 incomingBranch=L76 if (year == null)
```java
 138:     private List<ZpStatisticsReportTemporary> getDataByTime(Integer shId, DateTime start, DateTime end, Integer type) {
 139:         ZPExample example = new ZPExample(ZpStatisticsReportTemporary.class);
 140:         example.or().andEqualTo("shId", shId).andBetween("createTime", start, end).andEqualTo("type", type);
 141:         return statisticsReportTemporaryMapper.selectByExample(example);
 142:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.StatisticsReportServiceImpl sig=assembleItem(java.lang.Integer,java.util.List,java.lang.String,cn.hutool.core.date.DateTime,cn.hutool.core.date.DateTime) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/StatisticsReportServiceImpl.java#L122-L136 incomingBranch=L76 if (year == null)
```java
 122:     private ZpStatisticsReportTemporary assembleItem(Integer shId, List<ZpStatisticsReportTemporary> temporaryList,
 123:                                                      String dateNo, DateTime dayStart, DateTime dayEnd) {
 124:         int total = 0;
 125:         for (ZpStatisticsReportTemporary temporary : temporaryList) {
 126:             Date createTime = temporary.getCreateTime();
 127:             if ((createTime.after(dayStart) && createTime.before(dayEnd)) || DateUtil.isSameDay(createTime, dayStart)) {
 128:                 total += temporary.getCount();
 129:             }
 130:         }
 131:         ZpStatisticsReportTemporary item = new ZpStatisticsReportTemporary();
 132:         item.setTotal(total);
 133:         item.setDate(dateNo);
 134:         item.setShId(shId);
 135:         return item;
 136:     }
```
