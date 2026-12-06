# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::5bd7a47ff8dac2ff`
- routeId: `5bd7a47ff8dac2ff`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/admin/user/companyBusiness`
- resolvedPath: `/admin/user/companyBusiness`
- controller: `AdminMemberController`
- handlerSignature: `com.shy.admin.controller.AdminMemberController#companyBusiness(java.lang.String)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java`
- handlerSummary: 获取单位的工商信息
- authLevel: `public_ignore_path`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
- keyCrosscutting:
  - [auth.ignore-path] 安全链白名单（完全跳过认证与主体校验）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [aop.idempotent] 并发防重幂等锁（@Idempotent）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L64`、`xhy-common/src/main/java/com/shy/common/annotation/Idempotent.java#L28-L48`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L137`、`xhy-common/src/main/java/com/shy/common/util/IdempotentKeyUtil.java#L35-L246`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| companyName | query | java.lang.String | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_company_business
- tablesWritten: xhy_company_business

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=DML | table=xhy_company_business | operation=companyBusinessMapper.batchInsertSelectiveWithoutGeneratedKeys(businessList) | branch=L103 if (!businessList.isEmpty()) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/CompanyBusinessQueryServiceImpl.java#L104 | via=dao-method-heuristic
- #2 | kind=read | sqlOp=SELECT | table=xhy_company_business | operation=companyBusinessMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/CompanyBusinessQueryServiceImpl.java#L112 | via=SelectByExampleMapper.selectByExample
- #3 | kind=read | sqlOp=SELECT | table=xhy_company_business | operation=companyBusinessMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/CompanyBusinessQueryServiceImpl.java#L121 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103

### transactions（事务边界）
- tx#1 annotation=DataSource | src=@DataSource(DataSourceType.WRITE) | classFqn=com.shy.db.service.impl.CompanyBusinessQueryServiceImpl | method=getCompanyBusiness(java.lang.String) | evidence=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/CompanyBusinessQueryServiceImpl.java#L57

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_company_business ← operation=companyBusinessMapper.batchInsertSelectiveWithoutGeneratedKeys(businessList) callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/CompanyBusinessQueryServiceImpl.java#L104；branch=L103 if (!businessList.isEmpty())

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 1 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 443

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminMemberController sig=companyBusiness(java.lang.String) file=xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java#L99-L105 incomingBranch=None
```java
  99:     @GetMapping("companyBusiness")
 100:     @Operation(summary = "获取单位的工商信息")
 101:     @Idempotent(uniqSufIdx = {0})
 102:     public Object companyBusiness(@RequestParam String companyName) {
 103:         List<XhyCompanyBusiness> companyBusiness = companyBusinessQueryService.getCompanyBusiness(companyName);
 104:         return ResponseUtil.ok(companyBusiness);
 105:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.CompanyBusinessQueryServiceImpl sig=getCompanyBusiness(java.lang.String) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/CompanyBusinessQueryServiceImpl.java#L56-L107 incomingBranch=None
```java
  56:     @Override
  57:     @DataSource(DataSourceType.WRITE)
  58:     public List<XhyCompanyBusiness> getCompanyBusiness(String companyName) {
  59:         PageHelper.startPage(1, 20);
  60:         List<XhyCompanyBusiness> companyBusiness = selectCompanyBusinessByName(companyName);
  61:         if (!companyBusiness.isEmpty()) {
  62:             return companyBusiness;
  63:         }
  64:         List<CompanyBusinessInfo> companyBusinessInfo = CompanyInfoQuery.searchByCompanyName(companyName);
  65:         if (companyBusinessInfo == null || companyBusinessInfo.isEmpty()) {
  66:             return null;
  67:         }
  68:         Date now = new Date();
  69:         List<XhyCompanyBusiness> businessList = companyBusinessInfo.stream()
  70:                 .map(e -> {
  71:                     XhyCompanyBusiness business = new XhyCompanyBusiness();
  72:                     business.setId(SequenceUtils.getLongSequence());
  73:                     business.setCompanyName(e.getCompanyName());
  74:                     business.setCreditCode(e.getCreditCode());
  75:                     business.setRegisterNo(e.getRegNumber());
  76:                     business.setBusinessStatus(e.getRegStatus1());
  77:                     business.setOrganizationCode(e.getOrgNumber());
  78:                     business.setLegalRepresentative(e.getLegalPersonName());
  79:                     business.setRegisterFund(e.getRegCapital());
  80:                     business.setIncorporationDate(e.getEstablishTime());
  81:                     business.setCreateTime(now);
  82:                     return business;
  83:                 }).collect(Collectors.toList());
  84:         List<XhyCompanyBusiness> result = new ArrayList<>(businessList);
  85:         List<String> creditCodes = businessList.stream()
  86:                 .map(XhyCompanyBusiness::getCreditCode)
  87:                 .filter(StringUtils::isNotBlank)
  88:                 .distinct()
  89:                 .collect(Collectors.toList());
  90:         Set<String> existCreditCodes = selectCompanyBusinessByCreditCodes(creditCodes).stream()
  91:                 .map(XhyCompanyBusiness::getCreditCode)
  92:                 .collect(Collectors.toSet());
  93:         Set<String> pendingCreditCodes = new HashSet<>();
  94:         businessList.removeIf(e -> {
  95:             if (StringUtils.isBlank(e.getCreditCode())) {
  96:                 return true;
  97:             }
  98:             if (existCreditCodes.contains(e.getCreditCode())) {
  99:                 return true;
 100:             }
 101:             return !pendingCreditCodes.add(e.getCreditCode());
 102:         });
 103:         if (!businessList.isEmpty()) {
 104:             companyBusinessMapper.batchInsertSelectiveWithoutGeneratedKeys(businessList);
 105:         }
 106:         return result;
 107:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.CompanyBusinessQueryServiceImpl sig=selectCompanyBusinessByName(java.lang.String) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/CompanyBusinessQueryServiceImpl.java#L109-L113 incomingBranch=None
```java
 109:     private List<XhyCompanyBusiness> selectCompanyBusinessByName(String companyName) {
 110:         ZPExample example = new ZPExample(XhyCompanyBusiness.class);
 111:         example.or().andLike("companyName", "%" + companyName + "%");
 112:         return companyBusinessMapper.selectByExample(example);
 113:     }
```

### [4] role=other depth=2 class=com.shy.common.util.CompanyInfoQuery sig=searchByCompanyName(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/CompanyInfoQuery.java#L33-L64 incomingBranch=None
```java
  33:     public static List<CompanyBusinessInfo> searchByCompanyName(String companyName) {
  34:         long timestamp = System.currentTimeMillis();
  35:         String sign = DigestUtils.sha256Hex(APP_KEY + timestamp + APP_SECRET);
  36: 
  37:         Map<String, Object> params = new HashMap<>();
  38:         params.put("keyword", companyName);
  39: 
  40:         String result;
  41:         try (HttpResponse response = HttpRequest.get(SEARCH_URL)
  42:                 .header("appKey", APP_KEY)
  43:                 .header("timestamp", String.valueOf(timestamp))
  44:                 .header("sign", sign)
  45:                 .form(params)
  46:                 // 企业信息查询接口补超时（原来没有，对方不响应会挂住调用线程）
  47:                 .timeout(HttpTimeout.SHORT_API_MS)
  48:                 .execute()) {
  49:             result = response.body();
  50:         } catch (Exception e) {
  51:             log.error("查询公司信息接口异常", e);
  52:             return null;
  53:         }
  54: 
  55:         if (result == null) {
  56:             return null;
  57:         }
  58:         JSONObject resultJson = JSONObject.parseObject(result);
  59:         if (resultJson.getInteger("code") == 0) {
  60:             return JsonUtils.jsonToList(resultJson.getJSONObject("data").getJSONArray("items").toJSONString(), CompanyBusinessInfo.class);
  61:         }
  62:         log.info("查询公司{},信息失败: {}", companyName, resultJson.getString("msg"));
  63:         return null;
  64:     }
```

### [5] role=other depth=2 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=None
```java
  95:     /**
  96:      * 产生下一个ID
  97:      *
  98:      * @return long
  99:      */
 100:     public static synchronized long getLongSequence() {
 101:         long nowTime = getNowTime();
 102:         if (nowTime < lastStamp) {
 103:             throw new RuntimeException("Clock moved backwards.  Refusing to generate id");
 104:         }
 105: 
 106:         if (nowTime == lastStamp) {
 107:             // 相同毫秒内，序列号自增
 108:             sequence = (sequence + 1) & MAX_SEQUENCE;
 109:             // 同一毫秒的序列数已经达到最大
 110:             if (sequence == 0L) {
 111:                 nowTime = getNextMill();
 112:             }
 113:         } else {
 114:             // 不同毫秒内，序列号置为0
 115:             sequence = 0L;
 116:         }
 117: 
 118:         lastStamp = nowTime;
 119:         // 时间戳部分
 120:         return (nowTime - START_STAMP) << TIMESTAMP_LEFT
 121:                 // 应用标识部分
 122:                 | appId << APP_LEFT
 123:                 // 序列号部分
 124:                 | sequence;
 125:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.CompanyBusinessQueryServiceImpl sig=selectCompanyBusinessByCreditCodes(java.util.List) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/CompanyBusinessQueryServiceImpl.java#L115-L122 incomingBranch=None
```java
 115:     private List<XhyCompanyBusiness> selectCompanyBusinessByCreditCodes(List<String> creditCodes) {
 116:         if (CollUtil.isEmpty(creditCodes)) {
 117:             return Collections.emptyList();
 118:         }
 119:         ZPExample example = new ZPExample(XhyCompanyBusiness.class);
 120:         example.or().andIn("creditCode", creditCodes);
 121:         return companyBusinessMapper.selectByExample(example);
 122:     }
```

### [7] role=other depth=3 class=com.shy.common.util.SequenceUtils sig=getNowTime() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171 incomingBranch=None
```java
 169:     private static long getNowTime() {
 170:         return System.currentTimeMillis();
 171:     }
```

### [8] role=other depth=3 class=com.shy.common.util.SequenceUtils sig=getNextMill() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167 incomingBranch=L110 if (sequence == 0L)
```java
 161:     private static long getNextMill() {
 162:         long mill = getNowTime();
 163:         while (mill <= lastStamp) {
 164:             mill = getNowTime();
 165:         }
 166:         return mill;
 167:     }
```
