# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::e6b72358e4ebbcad`
- routeId: `e6b72358e4ebbcad`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/user/batchGenerateMemberRegion`
- resolvedPath: `/admin/user/batchGenerateMemberRegion`
- controller: `AdminMemberController`
- handlerSignature: `com.shy.admin.controller.AdminMemberController#batchGenerateMemberRegion(java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java`
- handlerSummary: 批量生成会员区域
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

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_form_field, xhy_global_form_config, xhy_member
- tablesWritten: xhy_form_answer, xhy_member

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L458 | via=SelectByExampleMapper.selectByExample
- #2 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.batchUpdateSelective(updateList) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572 | via=dao-method-heuristic
- #3 | kind=write | sqlOp=DML | table=xhy_member | operation=memberMapper.batchUpdateSelective(list) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRowWriteSupport.java#L52 | via=dao-method-heuristic
- #4 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #5 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
（无业务异常）

### transactions（事务边界）
- tx#1 annotation=Async | src=@Async("heavyTaskExecutor") | classFqn=com.shy.db.service.impl.MemberSyncServiceImpl | method=batchGenerateMemberRegion(java.lang.Integer,java.util.List) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSyncServiceImpl.java#L110

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49
- ev#2 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#3 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#4 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_form_answer ← operation=answerMapper.batchUpdateSelective(updateList) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572
- 表 xhy_member ← operation=memberMapper.batchUpdateSelective(list) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRowWriteSupport.java#L52

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 0 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminMemberController sig=batchGenerateMemberRegion(java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java#L356-L361 incomingBranch=None
```java
 356:     @PostMapping("batchGenerateMemberRegion")
 357:     @Operation(summary="批量生成会员区域")
 358:     public Object batchGenerateMemberRegion(@RequestShId Integer shId) {
 359:         memberService.batchGenerateMemberRegion(shId);
 360:         return ResponseUtil.ok();
 361:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.MemberServiceImpl sig=batchGenerateMemberRegion(java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L1160-L1163 incomingBranch=None
```java
1160:     @Override
1161:     public void batchGenerateMemberRegion(Integer shId) {
1162:         memberSyncService.batchGenerateMemberRegion(shId);
1163:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.MemberSyncServiceImpl sig=batchGenerateMemberRegion(java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSyncServiceImpl.java#L145-L152 incomingBranch=None
```java
 145:     @Override
 146:     public void batchGenerateMemberRegion(Integer shId) {
 147:         List<XhyMember> members = memberQueryService.listCompanyMembers(shId);
 148:         if (CollUtil.isEmpty(members)) {
 149:             return;
 150:         }
 151:         batchGenerateMemberRegion(shId, members);
 152:     }
```

### [4] role=service depth=3 class=com.shy.db.service.impl.MemberQueryServiceImpl sig=listCompanyMembers(java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L453-L459 incomingBranch=None
```java
 453:     @Override
 454:     public List<XhyMember> listCompanyMembers(Integer shId) {
 455:         ZPExample example = new ZPExample(XhyMember.class);
 456:         example.or().andEqualTo("shId", shId).andGreaterThan("companyId", 0)
 457:                 .andEqualTo("deleted", 0);
 458:         return memberMapper.selectByExample(example);
 459:     }
```

### [5] role=service depth=3 class=com.shy.db.service.impl.MemberSyncServiceImpl sig=batchGenerateMemberRegion(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSyncServiceImpl.java#L109-L143 incomingBranch=None
```java
 109:     @Override
 110:     @Async("heavyTaskExecutor")
 111:     public void batchGenerateMemberRegion(Integer shId, List<XhyMember> members) {
 112:         List<Long> companyIds = members.stream().map(XhyMember::getCompanyId).collect(Collectors.toList());
 113:         Map<Long, XhyCompany> companyMap = companyService.getByIds(companyIds);
 114:         List<XhyMember> memberList = new ArrayList<>();
 115:         for (XhyMember member : members) {
 116:             XhyCompany company = companyMap.get(member.getCompanyId());
 117:             if (company == null || StringUtils.isBlank(company.getWorkPlace())) {
 118:                 continue;
 119:             }
 120:             String[] geoInfo = TencentGeoUtil.getGeoCodeByAddress(company.getWorkPlace());
 121:             if (StringUtils.isNotBlank(geoInfo[2])) {
 122:                 XhyMember update = new XhyMember();
 123:                 update.setId(member.getId());
 124:                 update.setMemberRegionCode(geoInfo[2]);
 125:                 memberList.add(update);
 126:             }
 127:         }
 128:         if (memberList.isEmpty()) {
 129:             return;
 130:         }
 131:         memberWriteService.batchUpdateSelective(memberList);
 132:         Map<Long, String> map = memberList.stream().collect(Collectors.toMap(XhyMember::getId, XhyMember::getMemberRegionCode));
 133:         XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
 134:         List<XhyFormAnswer> formAnswers = formService.getAnsByRecordIds(shId, formConfig.getMemberPool(), new ArrayList<>(map.keySet()));
 135:         formAnswers.forEach(e -> {
 136:             String regionCode = map.get(e.getRecordId());
 137:             if (regionCode != null) {
 138:                 List<FormAnswerItem> answerItems = Collections.singletonList(new FormAnswerItem(RegionCache.getFullRegionName(regionCode), regionCode));
 139:                 e.getAnswer().put(MEMBER_REGION_CODE.getId().toString(), answerItems);
 140:             }
 141:         });
 142:         formService.batchUpdateAnswer(formAnswers);
 143:     }
```

### [6] role=service depth=4 class=com.shy.db.service.impl.CompanyServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L98-L101 incomingBranch=None
```java
  98:     @Override
  99:     public Map<Long, XhyCompany> getByIds(List<Long> companyIds) {
 100:         return companyQueryService.getByIds(companyIds);
 101:     }
```

### [7] role=other depth=4 class=com.shy.common.util.TencentGeoUtil sig=getGeoCodeByAddress(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/TencentGeoUtil.java#L27-L64 incomingBranch=None
```java
  27:     public static String[] getGeoCodeByAddress(String address) {
  28:         try {
  29:             return GaoDeLocationUtil.getGeoInfoByKeyword(address);
  30:         } catch (Exception e) {
  31:             log.error("geo地址：{}解析失败:{}", address, e.getMessage());
  32:             return new String[3];
  33:         }
  34: //        RestTemplate restTemplate = new RestTemplate();
  35: //        String[] ans = new String[3];
  36: //        try {
  37: //            String encodeAddr = URLEncoder.encode(address, StandardCharsets.UTF_8.name());
  38: //            ResponseEntity<String> responseEntity = restTemplate.getForEntity(String.format(API_URL, encodeAddr), String.class);
  39: //            String body = responseEntity.getBody();
  40: //            if (StringUtils.isNotBlank(body)) {
  41: //                JSONObject jsonObject = JSON.parseObject(body);
  42: //                if (jsonObject.getInteger("status") == 0) {
  43: //                    JSONObject result = jsonObject.getJSONObject("result");
  44: //                    JSONObject location = result.getJSONObject("location");
  45: //                    JSONObject regionCode = result.getJSONObject("ad_info");
  46: //                    ans[0] = location.getString("lng");
  47: //                    ans[1] = location.getString("lat");
  48: //                    String adCode = regionCode.getString("adcode");
  49: //                    if (StringUtils.isNotBlank(adCode) && adCode.length() > 6) {
  50: //                        adCode = adCode.substring(0, 6);
  51: //                    }
  52: //                    ans[2] = adCode;
  53: //                } else {
  54: //                    String errMessage = jsonObject.getString("message");
  55: //                    if (CommonUtil.isNotBlank(errMessage) && !errMessage.contains("查询无结果")) {
  56: //                        LOGGER.error("腾讯地图地址:{},解析失败：{}", address, jsonObject.getString("message"));
  57: //                    }
  58: //                }
  59: //            }
  60: //        } catch (Exception e) {
  61: //            log.error(e.getMessage(), e);
  62: //        }
  63: //        return ans;
  64:     }
```

### [8] role=service depth=4 class=com.shy.db.service.impl.MemberWriteServiceImpl sig=batchUpdateSelective(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L693-L696 incomingBranch=None
```java
 693:     @Override
 694:     public void batchUpdateSelective(List<XhyMember> list) {
 695:         memberRowWriteSupport.batchUpdateSelective(list);
 696:     }
```

### [9] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584 incomingBranch=None
```java
1580:     @Override
1581:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
1582:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
1583:         return formQueryService.getGlobalFormConfig(shId);
1584:     }
```

### [10] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getAnsByRecordIds(java.lang.Integer,java.lang.Long,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6203-L6226 incomingBranch=None
```java
6203:     @Override
6204:     public List<XhyFormAnswer> getAnsByRecordIds(Integer shId, Long formId, List<Long> recordId) {
6205:         if (CollUtil.isEmpty(recordId)) {
6206:             return new ArrayList<>(0);
6207:         }
6208:         //看当前表单是否引用自字段池，如果是的话，表单答案的formId为poolForm
6209:         XhyGlobalFormConfig formConfig = getGlobalFormConfig(shId);
6210:         Long poolForm = formConfig.subjectPoolForm(formId);
6211: 
6212:         // 分批按 recordId 查后合并（去重/批大小/告警由 BatchExecutor 处理），避免超长 IN 触发全表扫
6213:         List<XhyFormAnswer> answers = BatchExecutor.batch(log, recordId, CallerStackUtil.DEFAULT_BATCH_SIZE, batch -> {
6214:             ZPExample example = new ZPExample(XhyFormAnswer.class);
6215:             example.or().andEqualTo("shId", shId).andEqualTo("formId", poolForm).andIn("recordId", batch)
6216:                     .andEqualTo("deleted", 0);
6217:             example.setOrderByClause("idx asc");
6218:             return answerMapper.selectByExample(example);
6219:         });
6220:         // 分批会打乱批间顺序，按 idx 恢复原排序
6221:         answers.sort(Comparator.comparing(XhyFormAnswer::safeIdx));
6222: 
6223:         List<XhyFormField> fields = formFieldReadSupport.getFormAllFields(shId, formId);
6224:         answers.forEach(e -> e.trans2Answers(fields));
6225:         return answers;
6226:     }
```

### [11] role=other depth=4 class=com.shy.common.util.RegionCache sig=getFullRegionName(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RegionCache.java#L41-L59 incomingBranch=L137 if (regionCode != null)
```java
  41:     public static String getFullRegionName(String regionCode) {
  42:         if (StringUtils.isBlank(regionCode)) {
  43:             return null;
  44:         }
  45:         RegionInfo district = DISTRICT_MAP.get(regionCode);
  46:         if (district == null) {
  47:             RegionInfo regionCity = CITY_MAP.get(regionCode);
  48:             if (regionCity == null) {
  49:                 RegionInfo province = PROVINCE_MAP.get(regionCode);
  50:                 if (province == null) {
  51:                     return "";
  52:                 }
  53:                 return province.getRegionName();
  54:             }
  55:             return CODE_NAME_MAP.get(regionCity.getPId()) + "," + regionCity.getRegionName();
  56:         }
  57:         RegionInfo city = CITY_MAP.get(district.getPId().toString());
  58:         return CODE_NAME_MAP.get(city.getPId()) + "," + CODE_NAME_MAP.get(city.getId()) + "," + district.getRegionName();
  59:     }
```

### [12] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=batchUpdateAnswer(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3567-L3573 incomingBranch=None
```java
3567:     @Override
3568:     public void batchUpdateAnswer(List<XhyFormAnswer> updateList) {
3569:         if (updateList.isEmpty()) {
3570:             return;
3571:         }
3572:         answerMapper.batchUpdateSelective(updateList);
3573:     }
```

### [13] role=service depth=5 class=com.shy.db.service.CompanyQueryService sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/CompanyQueryService.java#L28-L28 incomingBranch=None
```java
  28:     Map<Long, XhyCompany> getByIds(List<Long> companyIds);
```

### [14] role=component depth=5 class=com.shy.common.util.GaoDeLocationUtil sig=getGeoInfoByKeyword(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/GaoDeLocationUtil.java#L31-L68 incomingBranch=None
```java
  31:     /**
  32:      * 通过地址关键字获取地址经纬度信息
  33:      *
  34:      * @param address address
  35:      * @return GeoInfo
  36:      */
  37:     public static String[] getGeoInfoByKeyword(String address) {
  38:         String url = searchUrl + "?output=JSON" + "&key=" + key + "&keywords=" + address;
  39:         String[] ans = new String[3];
  40:         // 高德接口补超时（原 HttpUtil.get 无超时入口）
  41:         String respStr = HttpRequest.get(url).timeout(HttpTimeout.SHORT_API_MS).execute().body();
  42:         if (StringUtils.isNotBlank(respStr)) {
  43:             try {
  44:                 JSONObject jsonObject = JSON.parseObject(respStr);
  45:                 if ("0".equals(jsonObject.getString("status"))) {
  46:                     //如果调用不成功，有可能是当天的额度用完了，尝试切换到地址搜索
  47:                     return getGeoInfoByAddr(address);
  48:                 } else if ("1".equals(jsonObject.getString("status")) && jsonObject.containsKey("pois")) {
  49:                     JSONArray jsonArray = jsonObject.getJSONArray("pois");
  50:                     if (!jsonArray.isEmpty()) {
  51:                         JSONObject geocodes = jsonArray.getJSONObject(0);
  52:                         if (geocodes.containsKey("location")) {
  53:                             String location = geocodes.getString("location");
  54:                             String[] lonLat = location.split(",");
  55:                             ans[0] = lonLat[0];
  56:                             ans[1] = lonLat[1];
  57:                             ans[2] = geocodes.getString("adcode");
  58:                         }
  59:                     }
  60:                 } else {
  61:                     log.info("高德地图地址解析异常： 地址:{},响应:{}", address, respStr);
  62:                 }
  63:             } catch (Exception ex) {
  64:                 log.error("respStr:" + respStr + "," + ex.getMessage(), ex);
  65:             }
  66:         }
  67:         return ans;
  68:     }
```

### [15] role=component depth=5 class=com.shy.db.service.impl.MemberRowWriteSupport sig=batchUpdateSelective(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRowWriteSupport.java#L41-L53 incomingBranch=None
```java
  41:     /**
  42:      * 批量更新会员行：统一补 updateTime 后批量提交
  43:      * （搬自 MemberWriteServiceImpl#batchUpdateSelective）
  44:      */
  45:     public void batchUpdateSelective(List<XhyMember> list) {
  46:         if (list.isEmpty()) {
  47:             return;
  48:         }
  49:         list.forEach(e -> {
  50:             e.setUpdateTime(new Date());
  51:         });
  52:         memberMapper.batchUpdateSelective(list);
  53:     }
```

### [16] role=service depth=5 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39 incomingBranch=None
```java
  35:     @Override
  36:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
  37:         // 与 FormServiceImpl#getGlobalFormConfig 逐字一致
  38:         return formConfigMapper.selectByPrimaryKey(shId);
  39:     }
```

### [17] role=component depth=5 class=com.shy.db.service.support.FormFieldReadSupport sig=getFormAllFields(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L30-L39 incomingBranch=None
```java
  30:     /**
  31:      * 取表单的全部字段（含协会级 shId=0 的系统字段）；与原 FormServiceImpl#getFormAllFields 逐字一致
  32:      */
  33:     public List<XhyFormField> getFormAllFields(Integer shId, Long formId) {
  34:         ZPExample example = new ZPExample(XhyFormField.class);
  35:         example.or().andIn("shId", Arrays.asList(shId, 0)).andEqualTo("formId", formId);
  36:         List<XhyFormField> formFields = fieldMapper.selectByExample(example);
  37:         fillOptionCounter(formFields);
  38:         return formFields;
  39:     }
```

### [18] role=component depth=6 class=com.shy.common.util.GaoDeLocationUtil sig=getGeoInfoByAddr(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/GaoDeLocationUtil.java#L70-L105 incomingBranch=L45 if ("0".equals(jsonObject.getString("status")))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=component depth=6 class=com.shy.db.service.support.FormFieldReadSupport sig=fillOptionCounter(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L41-L56 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=other depth=7 class=com.shy.common.util.RedisUtil sig=get(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146 incomingBranch=L47 if (e.getCounterEnable() && e.getOption() != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
