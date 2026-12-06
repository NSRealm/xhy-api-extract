# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::ebe285fa75dc0fcd`
- routeId: `ebe285fa75dc0fcd`
- service: `xhy-api`
- complexity: `BRANCHED`
- methods: GET
- declaredPath: `/admin/skillExam/score/log/detail`
- resolvedPath: `/admin/skillExam/score/log/detail`
- controller: `AdminSkillExamController`
- handlerSignature: `com.shy.admin.controller.AdminSkillExamController#scoreLogDetail(java.lang.Integer,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminSkillExamController.java`
- handlerSummary: 考评记录详情（修改前/后对比）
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
| id | query | java.lang.Long | True |  |  |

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
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2269`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2269`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_skill_exam_score_log
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_skill_exam_score_log | operation=skillExamScoreLogMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2268 | via=dao-method-heuristic

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(scoreLog == null,"考评记录不存在！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2269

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

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminSkillExamController sig=scoreLogDetail(java.lang.Integer,java.lang.Long) file=xhy-api/src/main/java/com/shy/admin/controller/AdminSkillExamController.java#L256-L260 incomingBranch=None
```java
 256:     @GetMapping("/score/log/detail")
 257:     @Operation(summary = "考评记录详情（修改前/后对比）")
 258:     public Object scoreLogDetail(@RequestShId Integer shId, @RequestParam Long id) {
 259:         return ResponseUtil.ok(skillExamService.getScoreLogDetail(shId, id));
 260:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.SkillExamServiceImpl sig=getScoreLogDetail(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2264-L2289 incomingBranch=None
```java
2264:     @Override
2265:     public Map<String, Object> getScoreLogDetail(Integer shId, Long id) {
2266:         ZPExample example = new ZPExample(XhySkillExamScoreLog.class);
2267:         example.and().andEqualTo("id", id).andEqualTo("shId", shId);
2268:         XhySkillExamScoreLog scoreLog = skillExamScoreLogMapper.selectByExampleLimitOne(example);
2269:         AssertUtils.error(scoreLog == null, "考评记录不存在！");
2270: 
2271:         Map<String, Object> result = new LinkedHashMap<>(14);
2272:         result.put("id", scoreLog.getId());
2273:         result.put("createTime", scoreLog.getCreateTime() == null ? null
2274:                 : DateUtil.format(scoreLog.getCreateTime(), DatePattern.NORM_DATETIME_PATTERN));
2275:         result.put("sourceType", scoreLog.getSourceType());
2276:         result.put("operatorName", scoreLog.getOperatorName());
2277:         result.put("candidateName", scoreLog.getCandidateName());
2278:         result.put("admissionNo", scoreLog.getAdmissionNo());
2279:         result.put("paperTitle", scoreLog.getPaperTitle());
2280:         result.put("pageName", scoreLog.getPageName());
2281: 
2282:         JSONObject before = parseScoreSnapshot(scoreLog.getBeforeSnapshot());
2283:         JSONObject after = parseScoreSnapshot(scoreLog.getAfterSnapshot());
2284:         result.put("hasSnapshot", before != null || after != null);
2285:         result.put("pageScoreBefore", before == null ? null : before.getDouble("pageScore"));
2286:         result.put("pageScoreAfter", after == null ? null : after.getDouble("pageScore"));
2287:         result.put("changes", buildScoreLogChanges(before, after));
2288:         return result;
2289:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.SkillExamServiceImpl sig=parseScoreSnapshot(java.lang.String) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2291-L2304 incomingBranch=None
```java
2291:     /**
2292:      * 日志快照解析；脏数据按「无快照」处理，避免打挂详情页
2293:      */
2294:     private JSONObject parseScoreSnapshot(String snapshotJson) {
2295:         if (StringUtils.isBlank(snapshotJson)) {
2296:             return null;
2297:         }
2298:         try {
2299:             return JSON.parseObject(snapshotJson);
2300:         } catch (Exception e) {
2301:             log.warn("评分日志快照解析失败，按无快照处理：{}", snapshotJson, e);
2302:             return null;
2303:         }
2304:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.SkillExamServiceImpl sig=buildScoreLogChanges(com.alibaba.fastjson.JSONObject,com.alibaba.fastjson.JSONObject) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2306-L2355 incomingBranch=None
```java
2306:     /**
2307:      * 组装变更明细：只列发生变化的评分项；fieldOrder 为该页全部评分项的顺序号（未变更项也占号）
2308:      */
2309:     private List<Map<String, Object>> buildScoreLogChanges(JSONObject before, JSONObject after) {
2310:         JSONArray afterFields = after == null ? null : after.getJSONArray("fields");
2311:         if (afterFields == null || afterFields.isEmpty()) {
2312:             return Collections.emptyList();
2313:         }
2314:         Map<String, JSONObject> beforeFieldMap = new LinkedHashMap<>();
2315:         JSONArray beforeFields = before == null ? null : before.getJSONArray("fields");
2316:         if (beforeFields != null) {
2317:             for (int i = 0; i < beforeFields.size(); i++) {
2318:                 JSONObject item = beforeFields.getJSONObject(i);
2319:                 if (item != null && item.get("fieldId") != null) {
2320:                     beforeFieldMap.put(String.valueOf(item.get("fieldId")), item);
2321:                 }
2322:             }
2323:         }
2324: 
2325:         List<Map<String, Object>> changes = new ArrayList<>();
2326:         for (int i = 0; i < afterFields.size(); i++) {
2327:             JSONObject afterField = afterFields.getJSONObject(i);
2328:             if (afterField == null) {
2329:                 continue;
2330:             }
2331:             Object fieldId = afterField.get("fieldId");
2332:             JSONObject beforeField = fieldId == null ? null : beforeFieldMap.get(String.valueOf(fieldId));
2333:             String beforeAnswer = beforeField == null ? "" : StringUtils.trimToEmpty(beforeField.getString("answer"));
2334:             String afterAnswer = StringUtils.trimToEmpty(afterField.getString("answer"));
2335:             BigDecimal beforeScore = beforeField == null ? null : beforeField.getBigDecimal("score");
2336:             BigDecimal afterScore = afterField.getBigDecimal("score");
2337:             boolean answerChanged = !StringUtils.equals(beforeAnswer, afterAnswer);
2338:             boolean scoreChanged = !isSameScore(beforeScore, afterScore);
2339:             if (!answerChanged && !scoreChanged) {
2340:                 continue;
2341:             }
2342:             Map<String, Object> change = new LinkedHashMap<>(8);
2343:             change.put("fieldId", fieldId);
2344:             change.put("fieldOrder", i + 1);
2345:             change.put("fieldName", afterField.getString("fieldName"));
2346:             change.put("beforeAnswer", beforeAnswer);
2347:             change.put("afterAnswer", afterAnswer);
2348:             change.put("beforeScore", beforeScore);
2349:             change.put("afterScore", afterScore);
2350:             // 变更前既无答案也无得分 → 该项为首次评分（手写签名这类无得分字段不算首次评分）
2351:             change.put("firstScore", StringUtils.isBlank(beforeAnswer) && beforeScore == null && afterScore != null);
2352:             changes.add(change);
2353:         }
2354:         return changes;
2355:     }
```

### [5] role=service depth=3 class=com.shy.db.service.impl.SkillExamServiceImpl sig=isSameScore(java.math.BigDecimal,java.math.BigDecimal) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2357-L2365 incomingBranch=None
```java
2357:     /**
2358:      * 分数是否相同（null 安全，忽略 BigDecimal scale 差异）
2359:      */
2360:     private boolean isSameScore(BigDecimal left, BigDecimal right) {
2361:         if (left == null || right == null) {
2362:             return left == null && right == null;
2363:         }
2364:         return left.compareTo(right) == 0;
2365:     }
```
