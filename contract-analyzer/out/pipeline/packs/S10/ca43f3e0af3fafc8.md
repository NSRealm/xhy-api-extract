# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::ca43f3e0af3fafc8`
- routeId: `ca43f3e0af3fafc8`
- service: `xhy-api`
- complexity: `SIMPLE_CRUD`
- methods: GET
- declaredPath: `/admin/sms/getRecordCountByType`
- resolvedPath: `/admin/sms/getRecordCountByType`
- controller: `AdminSmsController`
- handlerSignature: `com.shy.admin.controller.AdminSmsController#getRecordCountByType(java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminSmsController.java`
- handlerSummary: 短信统计
- handlerDoc: 按类型统计短信发送数量 @param shId  协会 id @return 各类型短信统计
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
- tablesRead: zp_chamber, zp_sms_record
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_chamber | operation=chamberMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SmsServiceImpl.java#L1100 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=zp_sms_record | operation=smsRecordMapper.selectRecordTotalByShId(shId) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SmsServiceImpl.java#L1114 | xmlEvidence=xhy-biz/xhy-biz-message/src/main/resources/com/shy/db/dao/TkSmsRecordMapper.xml#L36-38
- #3 | kind=read | sqlOp=SELECT | table=zp_sms_record | operation=smsRecordMapper.getSmsRecordCountByType(shId) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SmsServiceImpl.java#L1119 | xmlEvidence=xhy-biz/xhy-biz-message/src/main/resources/com/shy/db/dao/TkSmsRecordMapper.xml#L24-30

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

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminSmsController sig=getRecordCountByType(java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminSmsController.java#L253-L264 incomingBranch=None
```java
 253:     /**
 254:      * 按类型统计短信发送数量
 255:      *
 256:      * @param shId 协会 id
 257:      * @return 各类型短信统计
 258:      */
 259:     @GetMapping("/getRecordCountByType")
 260:     @Operation(summary = "短信统计")
 261:     public Object getRecordCountByType(@RequestShId Integer shId) {
 262:         Map<String, Object> map = smsService.getSmsRecordCountByType(shId);
 263:         return ResponseUtil.ok(map);
 264:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.SmsServiceImpl sig=getSmsRecordCountByType(java.lang.Integer) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SmsServiceImpl.java#L1098-L1153 incomingBranch=None
```java
1098:     @Override
1099:     public Map<String, Object> getSmsRecordCountByType(Integer shId) {
1100:         TkChamber chamber = chamberMapper.selectByPrimaryKey(shId);
1101:         if (chamber == null) {
1102:             return null;
1103:         }
1104: 
1105:         List<SmsTemplateEnum> templateEnums = SmsTemplateEnum.getAll();
1106: 
1107:         Integer smsNumber = chamber.getSmsNumber();
1108:         for (SmsTemplateEnum templateEnum : templateEnums) {
1109:             templateEnum.setSendStatus(smsNumber < 1 && 0 == templateEnum.getOverdraft() ? 0 : 1);
1110:         }
1111: 
1112:         int costCountTotal = 0;
1113: 
1114:         Integer recordTotal = smsRecordMapper.selectRecordTotalByShId(shId);
1115: 
1116:         String smsClosed = chamber.getCloseSms() == null ? "" : chamber.getCloseSms();
1117:         List<Integer> closed = Arrays.stream(smsClosed.split(",")).filter(StringUtils::isNotBlank).map(Integer::parseInt).collect(Collectors.toList());
1118: 
1119:         List<ZpSmsRecordCountByType> typeRecordCountList = smsRecordMapper.getSmsRecordCountByType(shId);
1120:         Map<Integer, ZpSmsRecordCountByType> countMap = typeRecordCountList.stream().collect(Collectors.toMap(ZpSmsRecordCountByType::getId, e -> e));
1121: 
1122:         List<TkSmsTemplateForStatistics> resultList = new ArrayList<>();
1123:         for (SmsTemplateEnum item : templateEnums) {
1124:             TkSmsTemplateForStatistics statistic = new TkSmsTemplateForStatistics();
1125:             statistic.setId(item.getType());
1126:             statistic.setType(item.getTypeName());
1127:             statistic.setContent(item.getTemplateContent());
1128:             statistic.setReceiver(item.getReceiver());
1129:             statistic.setOverdraft(item.getOverdraft().toString());
1130:             statistic.setSendStatus(item.getSendStatus());
1131:             statistic.setTotal(0);
1132: 
1133:             ZpSmsRecordCountByType count = countMap.getOrDefault(item.getType(), new ZpSmsRecordCountByType());
1134:             statistic.setTotal(count.getTotal() == null ? 0 : count.getTotal());
1135:             statistic.setClose(closed.contains(statistic.getId()) ? 1 : 0);
1136: 
1137:             costCountTotal += statistic.getTotal();
1138: 
1139:             if (1 == statistic.getSendStatus() && 1 == statistic.getClose()) {
1140:                 statistic.setSendStatus(2);
1141:             }
1142: 
1143:             resultList.add(statistic);
1144:         }
1145: 
1146:         Map<String, Object> map = new HashMap<>();
1147:         map.put("smsNumber", smsNumber);
1148:         map.put("costCountTotal", costCountTotal);
1149:         map.put("recordTotal", recordTotal);
1150:         map.put("resultList", resultList);
1151: 
1152:         return map;
1153:     }
```
