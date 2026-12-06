# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::63ae8aeda515e0cc`
- routeId: `63ae8aeda515e0cc`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/${minaCp.name}/wx/member_guide/tabs`
- resolvedPath: `/mina/wx/member_guide/tabs`
- controller: `WxMemberGuideController`
- handlerSignature: `com.shy.wx.controller.WxMemberGuideController#tabs(java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxMemberGuideController.java`
- handlerSummary: 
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

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | return | 200 | 0 | json | application/json |  |
| 3 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 4 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_member, xhy_mina_style_config, zp_job, zp_member_guide
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_mina_style_config | operation=minaStyleConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L63 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=zp_member_guide | operation=memberGuideMapper.getListByJobIds(shId,jobIds) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L302 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/TkMemberGuideMapper.xml#L130-144 | dynamicTags=foreach
- #3 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberGuideMapper.getListByJobIds(shId,jobIds) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L302 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/TkMemberGuideMapper.xml#L130-144 | dynamicTags=foreach
- #4 | kind=read | sqlOp=SELECT | table=zp_member_guide | operation=memberGuideMapper.getListByJobIds(shId,jobIds) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L310 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/TkMemberGuideMapper.xml#L130-144 | dynamicTags=foreach
- #5 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberGuideMapper.getListByJobIds(shId,jobIds) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L310 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/TkMemberGuideMapper.xml#L130-144 | dynamicTags=foreach
- #6 | kind=read | sqlOp=SELECT | table=zp_member_guide | operation=memberGuideMapper.getListByJobIds(shId,jobIds) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L318 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/TkMemberGuideMapper.xml#L130-144 | dynamicTags=foreach
- #7 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberGuideMapper.getListByJobIds(shId,jobIds) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L318 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/TkMemberGuideMapper.xml#L130-144 | dynamicTags=foreach
- #8 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L927 | via=SelectByExampleMapper.selectByExample
- #9 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L664 | via=SelectByExampleMapper.selectByExample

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
- 0, 443, 445

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxMemberGuideController sig=tabs(java.lang.Integer) file=xhy-api/src/main/java/com/shy/wx/controller/WxMemberGuideController.java#L42-L51 incomingBranch=None
```java
  42:     @GetMapping("tabs")
  43:     @ApiDeprecated(version = "3.2.2")
  44:     public Object tabs(@RequestParam Integer shId) {
  45:         XhyMinaStyleConfig chamberSetting = chamberConfigService.getMinaStyleConfig(shId);
  46:         if (chamberSetting.getMemberTitle() == 1) {
  47:             return ResponseUtil.ok();
  48:         }
  49:         List<Integer> memberTabs = memberGuideService.getMemberTabs(shId);
  50:         return ResponseUtil.ok(memberTabs);
  51:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ChamberConfigServiceImpl sig=getMinaStyleConfig(java.lang.Integer) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L61-L64 incomingBranch=None
```java
  61:     @Override
  62:     public XhyMinaStyleConfig getMinaStyleConfig(Integer shId) {
  63:         return minaStyleConfigMapper.selectByPrimaryKey(shId);
  64:     }
```

### [3] role=service depth=1 class=com.shy.db.service.impl.MemberGuideServiceImpl sig=getMemberTabs(java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L296-L323 incomingBranch=None
```java
 296:     @Override
 297:     public List<Integer> getMemberTabs(Integer shId) {
 298:         List<Integer> result = new ArrayList<>();
 299: 
 300:         List<Integer> jobIds = jobService.getJobIdsByLessRoleCode(1, shId, 0);
 301:         PageHelper.startPage(1, 1, false);
 302:         List<WxMemberGuide> list = jobIds.isEmpty() ? new ArrayList<>() : memberGuideMapper.getListByJobIds(shId, jobIds);
 303:         if (!list.isEmpty()) {
 304:             result.add(1);
 305:         }
 306:         PageHelper.clearPage();
 307: 
 308:         jobIds = jobService.getJobIdsByRoleCode(shId, 2, 0);
 309:         PageHelper.startPage(1, 1, false);
 310:         list = jobIds.isEmpty() ? new ArrayList<>() : memberGuideMapper.getListByJobIds(shId, jobIds);
 311:         if (!list.isEmpty()) {
 312:             result.add(2);
 313:         }
 314:         PageHelper.clearPage();
 315: 
 316:         jobIds = jobService.getJobIdsByRoleCode(shId, 3, 0);
 317:         PageHelper.startPage(1, 1, false);
 318:         list = jobIds.isEmpty() ? new ArrayList<>() : memberGuideMapper.getListByJobIds(shId, jobIds);
 319:         if (!list.isEmpty()) {
 320:             result.add(3);
 321:         }
 322:         return result;
 323:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.JobServiceImpl sig=getJobIdsByLessRoleCode(java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L917-L929 incomingBranch=None
```java
 917:     @Override
 918:     public List<Integer> getJobIdsByLessRoleCode(Integer roleCode, Integer shId, Integer branchId) {
 919:         ZPExample example = new ZPExample(TKJob.class);
 920:         Example.Criteria criteria = example.or().andEqualTo("shId", shId)
 921:                 .andEqualTo("type", 1)
 922:                 .andEqualTo("deleted", 0).andEqualTo("forbidden", 0)
 923:                 .andLessThanOrEqualTo("roleCode", roleCode);
 924:         if (branchId != null) {
 925:             criteria.andEqualTo("branchId", branchId);
 926:         }
 927:         List<TKJob> jobList = jobMapper.selectByExample(example);
 928:         return jobList.stream().map(TKJob::getId).collect(Collectors.toList());
 929:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.JobServiceImpl sig=getJobIdsByRoleCode(java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L654-L666 incomingBranch=None
```java
 654:     @Override
 655:     public List<Integer> getJobIdsByRoleCode(Integer shId, Integer roleCode, Integer branchId) {
 656:         ZPExample example = new ZPExample(TKJob.class);
 657:         Example.Criteria criteria = example.or().andEqualTo("shId", shId)
 658:                 .andEqualTo("deleted", 0).andEqualTo("forbidden", 0)
 659:                 .andEqualTo("roleCode", roleCode);
 660: 
 661:         if (branchId != null) {
 662:             criteria.andEqualTo("branchId", branchId);
 663:         }
 664:         List<TKJob> jobList = jobMapper.selectByExample(example);
 665:         return jobList.stream().map(TKJob::getId).collect(Collectors.toList());
 666:     }
```
