# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::6b5d5cd42aaa6efb`
- routeId: `6b5d5cd42aaa6efb`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/${minaCp.name}/wx/activity/list_by_categorySnV3`
- resolvedPath: `/mina/wx/activity/list_by_categorySnV3`
- controller: `WxActivityController`
- handlerSignature: `com.shy.wx.controller.WxActivityController#getListV3(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxActivityController.java`
- handlerSummary: 活动列表（双轨 VO）
- authLevel: `mina_bearer_or_legacy`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.mina-anonymous] 会员端 /mina/** 匿名准入；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | query | java.lang.Integer | True |  |  |
| categorySn | query | java.lang.Integer | False |  |  |
| page | query | java.lang.Integer | False | 1 |  |
| branchId | query | java.lang.Integer | False |  |  |
| limit | query | java.lang.Integer | False | 10 |  |
| roleCode | query | java.lang.Integer | False | 5 |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（1 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1887`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_activity, xhy_mina_style_config, xhy_sign_request_fee, xhy_sign_up_info, xhy_sign_up_request
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_mina_style_config | operation=minaStyleConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L63 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=xhy_activity | operation=activityMapper.getNotOverActivity(shId,categorySns,title,branchId) | branch=L1908 if (showOverActivity != null && !showOverActivity) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1909 | xmlEvidence=xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/XhyActivityMapper.xml#L182-299 | dynamicTags=foreach/if
- #3 | kind=read | sqlOp=SELECT | table=xhy_sign_up_info | operation=activityMapper.getNotOverActivity(shId,categorySns,title,branchId) | branch=L1908 if (showOverActivity != null && !showOverActivity) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1909 | xmlEvidence=xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/XhyActivityMapper.xml#L182-299 | dynamicTags=foreach/if
- #4 | kind=read | sqlOp=SELECT | table=xhy_activity | operation=activityMapper.selectWxListByCategorySn(shId,categorySns,branchId,title) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1911 | xmlEvidence=xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/XhyActivityMapper.xml#L300-358 | dynamicTags=foreach/if
- #5 | kind=read | sqlOp=SELECT | table=xhy_sign_up_info | operation=activityMapper.selectWxListByCategorySn(shId,categorySns,branchId,title) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1911 | xmlEvidence=xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/XhyActivityMapper.xml#L300-358 | dynamicTags=foreach/if
- #6 | kind=read | sqlOp=SELECT | table=xhy_sign_up_info | operation=signUpInfoMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L147 | via=SelectByExampleMapper.selectByExample
- #7 | kind=read | sqlOp=SELECT | table=xhy_sign_up_request | operation=requestMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpRequestQuerySupport.java#L71 | via=SelectByExampleMapper.selectByExample
- #8 | kind=read | sqlOp=SELECT | table=xhy_sign_request_fee | operation=requestFeeMapper.getTotalFeeByRequestId(requestIds) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpRequestQuerySupport.java#L82 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignRequestFeeMapper.xml#L69-78 | dynamicTags=foreach

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L1886 if (minaStyleConfig == null) | snippet=new ValidateException("参数错误！") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1887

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
- 本接口共 2 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxActivityController sig=getListV3(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-api/src/main/java/com/shy/wx/controller/WxActivityController.java#L67-L72 incomingBranch=None
```java
  67:     @GetMapping("/list_by_categorySnV3")
  68:     @Operation(summary="活动列表（双轨 VO）")
  69:     public Object getListV3(@RequestParam Integer shId, Integer categorySn, @RequestParam(defaultValue = "1") Integer page, Integer branchId,
  70:                             @RequestParam(defaultValue = "10") Integer limit, @RequestParam(defaultValue = "5") Integer roleCode) {
  71:         return ResponseUtil.ok(activityService.getListByCategorySnV3(shId, categorySn, roleCode, page, limit, branchId));
  72:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ActivityServiceImpl sig=getListByCategorySnV3(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L438-L442 incomingBranch=None
```java
 438:     @Override
 439:     public Map<String, Object> getListByCategorySnV3(Integer shId, Integer categorySn, Integer roleCode, Integer page,
 440:                                                        Integer limit, Integer branchId) {
 441:         return wrapMapListWithActivityListItemVos(getListByCategorySn(shId, categorySn, roleCode, page, limit, branchId));
 442:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ActivityServiceImpl sig=wrapMapListWithActivityListItemVos(java.util.Map) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L459-L472 incomingBranch=None
```java
 459:     private Map<String, Object> wrapMapListWithActivityListItemVos(Map<String, Object> source) {
 460:         if (source == null) {
 461:             return null;
 462:         }
 463:         Object listObj = source.get("list");
 464:         if (!(listObj instanceof List)) {
 465:             return source;
 466:         }
 467:         @SuppressWarnings("unchecked")
 468:         List<XhyActivity> list = (List<XhyActivity>) listObj;
 469:         Map<String, Object> resp = new HashMap<>(source);
 470:         resp.put("list", buildActivityListItemVos(list));
 471:         return resp;
 472:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.ActivityServiceImpl sig=getListByCategorySn(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1882-L1898 incomingBranch=None
```java
1882:     @Override
1883:     public Map<String, Object> getListByCategorySn(Integer shId, Integer categorySn, Integer roleCode, Integer page,
1884:                                                    Integer limit, Integer branchId) {
1885:         XhyMinaStyleConfig minaStyleConfig = chamberConfigService.getMinaStyleConfig(shId);
1886:         if (minaStyleConfig == null) {
1887:             throw new ValidateException("参数错误！");
1888:         }
1889: 
1890:         PageHelper.startPage(page, limit);
1891:         List<XhyActivity> list = selectWxListByCategorySn(shId, categorySn, null, branchId, minaStyleConfig.getShowOverActivity());
1892:         setAlreadyRegisterCount(shId, list);
1893: 
1894:         Map<String, Object> map = new HashMap<>();
1895:         map.put("count", ((int) PageInfo.of(list).getTotal()));
1896:         map.put("list", list);
1897:         return map;
1898:     }
```

### [5] role=service depth=3 class=com.shy.db.service.impl.ActivityServiceImpl sig=buildActivityListItemVos(java.util.List) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L419-L436 incomingBranch=None
```java
 419:     @Override
 420:     public List<ActivityListItemVo> buildActivityListItemVos(List<XhyActivity> activities) {
 421:         if (activities == null || activities.isEmpty()) {
 422:             return Collections.emptyList();
 423:         }
 424:         List<Integer> subjectIds = activities.stream()
 425:                 .map(XhyActivity::getId)
 426:                 .filter(Objects::nonNull)
 427:                 .collect(Collectors.toList());
 428:         Map<Long, XhySignUpInfo> signUpInfoMap = loadSignUpInfoMapByActivityIds(subjectIds);
 429:         return activities.stream().map(activity -> {
 430:             legacyMinaAssembler.clearSignUpTransientFields(activity);
 431:             ActivityListItemVo vo = new ActivityListItemVo();
 432:             vo.setActivity(activity);
 433:             vo.setSignUpInfo(signUpInfoMap.get(activity.getId().longValue()));
 434:             return vo;
 435:         }).collect(Collectors.toList());
 436:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.ChamberConfigServiceImpl sig=getMinaStyleConfig(java.lang.Integer) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L61-L64 incomingBranch=None
```java
  61:     @Override
  62:     public XhyMinaStyleConfig getMinaStyleConfig(Integer shId) {
  63:         return minaStyleConfigMapper.selectByPrimaryKey(shId);
  64:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.ActivityServiceImpl sig=selectWxListByCategorySn(java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Boolean) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1900-L1903 incomingBranch=None
```java
1900:     private List<XhyActivity> selectWxListByCategorySn(Integer shId, Integer categorySn, String title,
1901:                                                        Integer branchId, Boolean showOverActivity) {
1902:         return this.selectPcListByCategorySn(shId, categorySn == null ? null : categorySn.toString(), title, branchId, showOverActivity);
1903:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.ActivityServiceImpl sig=setAlreadyRegisterCount(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1930-L1953 incomingBranch=None
```java
1930:     private void setAlreadyRegisterCount(Integer shId, List<XhyActivity> activityList) {
1931:         if (null == activityList || activityList.isEmpty()) {
1932:             return;
1933:         }
1934:         //获取活动的报名信息
1935:         List<Integer> subjectIds = activityList.stream().map(XhyActivity::getId).filter(Objects::nonNull).collect(Collectors.toList());
1936:         List<XhySignUpInfo> signUpInfos = signUpInfoService.getListBySubjectIds(subjectIds, 1);
1937:         Map<Long, XhySignUpInfo> signUpInfoMap = signUpInfos.stream().collect(Collectors.toMap(XhySignUpInfo::getSubjectId, e -> e));
1938:         //报名信息添加到活动对象
1939:         legacyMinaAssembler.mergeToActivities(activityList, signUpInfoMap);
1940:         //获取已报名人数
1941:         List<Long> suIds = signUpInfos.stream().map(XhySignUpInfo::getId).collect(Collectors.toList());
1942:         Map<Long, Integer> registrationNumMap = signUpUserService.getRegisterAlreadyNum(shId, suIds);
1943:         for (XhyActivity item : activityList) {
1944:             if (null == item) {
1945:                 continue;
1946:             }
1947:             if (StringUtils.isNotEmpty(item.getThumbImg())) {
1948:                 item.setThumbImg((item.getThumbImg().split(","))[0]);
1949:             }
1950:             Integer registrationAlreadyNum = registrationNumMap.get(item.getSuId());
1951:             item.setRegistrationAlready(registrationAlreadyNum);
1952:         }
1953:     }
```

### [9] role=service depth=4 class=com.shy.db.service.impl.ActivityServiceImpl sig=loadSignUpInfoMapByActivityIds(java.util.List) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L474-L483 incomingBranch=None
```java
 474:     private Map<Long, XhySignUpInfo> loadSignUpInfoMapByActivityIds(List<Integer> activityIds) {
 475:         if (activityIds == null || activityIds.isEmpty()) {
 476:             return Collections.emptyMap();
 477:         }
 478:         List<XhySignUpInfo> signUpInfos = signUpInfoService.getListBySubjectIds(activityIds, SignUpTypeEnum.ACTIVITY.getType());
 479:         if (signUpInfos == null || signUpInfos.isEmpty()) {
 480:             return Collections.emptyMap();
 481:         }
 482:         return signUpInfos.stream().collect(Collectors.toMap(XhySignUpInfo::getSubjectId, e -> e, (a, b) -> a));
 483:     }
```

### [10] role=component depth=4 class=com.shy.db.support.LegacyMinaActivitySignUpAssembler sig=clearSignUpTransientFields(com.shy.db.entity.XhyActivity) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/support/LegacyMinaActivitySignUpAssembler.java#L86-L113 incomingBranch=None
```java
  86:     /**
  87:      * V3 双轨详情：报名配置只放在 {@link XhySignUpInfo}，清除 activity 上 legacy 报名 Transient，避免与 signUpInfo 重复。
  88:      */
  89:     public void clearSignUpTransientFields(XhyActivity activity) {
  90:         if (activity == null) {
  91:             return;
  92:         }
  93:         activity.setSuId(null);
  94:         activity.setRegistrationBeginsTime(null);
  95:         activity.setRegistrationEndTime(null);
  96:         activity.setLiveAudit(null);
  97:         activity.setNeedAudit(null);
  98:         activity.setCanCancel(null);
  99:         activity.setFeeDesc(null);
 100:         activity.setFeeRemark(null);
 101:         activity.setCertId(null);
 102:         activity.setDivideDelayDay(null);
 103:         activity.setCanMultiRegister(null);
 104:         activity.setCanSelfRegister(null);
 105:         activity.setCompanyAuditRequired(null);
 106:         activity.setCanCodeBuy(null);
 107:         activity.setRegistrationNum(null);
 108:         activity.setNeedSignCredit(null);
 109:         activity.setOpenDiscount(null);
 110:         activity.setOpenOfferDiscount(null);
 111:         activity.setMultiRegisterLimit(null);
 112:         activity.setNeedCertId(null);
 113:     }
```

### [11] role=service depth=4 class=com.shy.db.service.impl.ActivityServiceImpl sig=selectPcListByCategorySn(java.lang.Integer,java.lang.String,java.lang.String,java.lang.Integer,java.lang.Boolean) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1905-L1912 incomingBranch=None
```java
1905:     private List<XhyActivity> selectPcListByCategorySn(Integer shId, String categorySn, String title,
1906:                                                        Integer branchId, Boolean showOverActivity) {
1907:         List<String> categorySns = CommonUtil.isNotBlank(categorySn) && !"14".equals(categorySn) ? Arrays.asList(categorySn.split(",")) : null;
1908:         if (showOverActivity != null && !showOverActivity) {
1909:             return activityMapper.getNotOverActivity(shId, categorySns, title, branchId);
1910:         }
1911:         return activityMapper.selectWxListByCategorySn(shId, categorySns, branchId, title);
1912:     }
```

### [12] role=service depth=4 class=com.shy.db.service.impl.SignUpInfoServiceImpl sig=getListBySubjectIds(java.util.List,int) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L139-L148 incomingBranch=None
```java
 139:     @Override
 140:     public List<XhySignUpInfo> getListBySubjectIds(List<?> subjectIds, int type) {
 141:         if (subjectIds.isEmpty()) {
 142:             return new ArrayList<>(0);
 143:         }
 144:         ZPExample example = new ZPExample(XhySignUpInfo.class);
 145:         example.or().andIn("subjectId", subjectIds).andEqualTo("type", type)
 146:                 .andEqualTo("deleted", 0);
 147:         return signUpInfoMapper.selectByExample(example);
 148:     }
```

### [13] role=component depth=4 class=com.shy.db.support.LegacyMinaActivitySignUpAssembler sig=mergeToActivities(java.util.List,java.util.Map) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/support/LegacyMinaActivitySignUpAssembler.java#L51-L59 incomingBranch=None
```java
  51:     public void mergeToActivities(List<XhyActivity> activityList, Map<Long, XhySignUpInfo> infoMap) {
  52:         if (activityList == null || activityList.isEmpty()) {
  53:             return;
  54:         }
  55:         activityList.forEach(activity -> {
  56:             XhySignUpInfo signUpInfo = infoMap.getOrDefault(activity.getId().longValue(), new XhySignUpInfo());
  57:             mergeToActivity(activity, signUpInfo);
  58:         });
  59:     }
```

### [14] role=service depth=4 class=com.shy.db.service.impl.SignUpUserServiceImpl sig=getRegisterAlreadyNum(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L285-L288 incomingBranch=None
```java
 285:     @Override
 286:     public Map<Long, Integer> getRegisterAlreadyNum(Integer shId, List<Long> suIds) {
 287:         return signUpUserBasicService.getRegisterAlreadyNum(shId, suIds);
 288:     }
```

### [15] role=component depth=5 class=com.shy.db.support.LegacyMinaActivitySignUpAssembler sig=mergeToActivity(com.shy.db.entity.XhyActivity,com.shy.db.entity.XhySignUpInfo) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/support/LegacyMinaActivitySignUpAssembler.java#L61-L84 incomingBranch=None
```java
  61:     public void mergeToActivity(XhyActivity activity, XhySignUpInfo signUpInfo) {
  62:         if (signUpInfo == null || signUpInfo.getId() == null) {
  63:             return;
  64:         }
  65:         activity.setSuId(signUpInfo.getId());
  66:         activity.setRegistrationBeginsTime(signUpInfo.getStartTime());
  67:         activity.setRegistrationEndTime(signUpInfo.getEndTime());
  68:         activity.setLiveAudit(signUpInfo.getLiveAudit());
  69:         activity.setNeedAudit(signUpInfo.getNeedAudit());
  70:         activity.setCanCancel(signUpInfo.getCanCancel());
  71:         activity.setFeeDesc(signUpInfo.getFeeDesc());
  72:         activity.setFeeRemark(signUpInfo.getFeeRemark());
  73:         activity.setCertId(signUpInfo.getCertId());
  74:         activity.setDivideDelayDay(signUpInfo.getDivideDelayDay());
  75:         activity.setCanMultiRegister(signUpInfo.getCanMultiRegister());
  76:         activity.setCanSelfRegister(signUpInfo.getCanSelfRegister());
  77:         activity.setCanCodeBuy(signUpInfo.getCanCodeBuy());
  78:         activity.setRegistrationNum(signUpInfo.getRegistrationLimit());
  79:         activity.setNeedSignCredit(signUpInfo.getNeedSignCredit());
  80:         activity.setOpenDiscount(signUpInfo.getOpenDiscount());
  81:         activity.setOpenOfferDiscount(signUpInfo.getOpenOfferDiscount());
  82:         activity.setMultiRegisterLimit(signUpInfo.getMultiRegisterLimit());
  83:         activity.setNeedCertId(signUpInfo.getNeedCertId());
  84:     }
```

### [16] role=service depth=5 class=com.shy.db.service.impl.SignUpUserBasicServiceImpl sig=getRegisterAlreadyNum(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L472-L487 incomingBranch=None
```java
 472:     @Override
 473:     public Map<Long, Integer> getRegisterAlreadyNum(Integer shId, List<Long> suIds) {
 474:         Map<Long, Integer> map = new HashMap<>();
 475:         if (suIds == null || suIds.isEmpty()) {
 476:             return map;
 477:         }
 478:         //获取所有报名请求信息
 479:         Map<Long, List<XhySignUpRequest>> requestMap = signUpRequestQuerySupport.getRequestBySuIds(shId, suIds);
 480:         //获取费用信息
 481:         List<Long> requestIds = requestMap.values().stream().flatMap(Collection::stream).map(XhySignUpRequest::getId)
 482:                 .distinct().collect(Collectors.toList());
 483:         Map<Long, BigDecimal> totalFeeMap = signUpRequestQuerySupport.getTotalFeeByRequestId(requestIds);
 484:         //获取已报名数量
 485:         return requestMap.entrySet().stream().collect(
 486:                 Collectors.toMap(Map.Entry::getKey, e -> getEffectiveCount(e.getValue(), totalFeeMap)));
 487:     }
```

### [17] role=component depth=6 class=com.shy.db.service.support.SignUpRequestQuerySupport sig=getRequestBySuIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpRequestQuerySupport.java#L60-L72 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=component depth=6 class=com.shy.db.service.support.SignUpRequestQuerySupport sig=getTotalFeeByRequestId(java.util.List) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpRequestQuerySupport.java#L74-L84 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=service depth=6 class=com.shy.db.service.impl.SignUpUserBasicServiceImpl sig=getEffectiveCount(java.util.List,java.util.Map) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L489-L512 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
