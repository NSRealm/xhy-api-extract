# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::ec6caabed992e66b`
- routeId: `ec6caabed992e66b`
- service: `xhy-api`
- complexity: `BRANCHED`
- methods: GET
- declaredPath: `/admin/job/listV2`
- resolvedPath: `/admin/job/listV2`
- controller: `AdminJobController`
- handlerSignature: `com.shy.admin.controller.AdminJobController#getJobList(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.util.List)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminJobController.java`
- handlerSummary: 获取职务列表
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
| roleCode | query | java.lang.Integer | False |  |  |
| branchId | query | java.lang.Integer | False |  |  |
| type | query | java.lang.Integer | False | 1 |  |
| branchType | query | java.lang.Integer | False |  |  |
| memberType | query | java.lang.Integer | False |  |  |
| includeJobIds | query | java.util.List<java.lang.Integer> | False |  |  |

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
- tablesRead: zp_chamber_branch, zp_job
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L265 | via=SelectByExampleMapper.selectByExample
- #2 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByPrimaryKey(id) | branch=L252 if (branchType == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L276 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey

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

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminJobController sig=getJobList(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.util.List) file=xhy-api/src/main/java/com/shy/admin/controller/AdminJobController.java#L32-L44 incomingBranch=None
```java
  32:     @GetMapping("/listV2")
  33:     @Operation(summary = "获取职务列表", parameters = {
  34:             @Parameter(name = "type", description = "列表类型 1会员等级职务 2任职职务"),
  35:             @Parameter(name = "branchType", description = "任职机构类型 1 分会 2专委会"),
  36:             @Parameter(name = "memberType", description = "适用会员类型 1个人 2单位（仅会员等级生效，返回该类型+共用）")
  37:     })
  38:     public Object getJobList(@RequestShId Integer shId, Integer roleCode, Integer branchId,
  39:                                @RequestParam(defaultValue = "1") Integer type, Integer branchType,
  40:                                Integer memberType, @RequestParam(required = false) List<Integer> includeJobIds) {
  41:         Map<String, Object> map = jobService.getJobList(shId, roleCode, branchId, type, branchType,
  42:                 memberType, includeJobIds);
  43:         return ResponseUtil.ok(map);
  44:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.JobServiceImpl sig=getJobList(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L198-L216 incomingBranch=None
```java
 198:     @Override
 199:     public Map<String, Object> getJobList(Integer shId, Integer roleCode, Integer branchId, Integer type, Integer branchType,
 200:                                           Integer memberType, List<Integer> includeJobIds) {
 201:         List<TKJob> jobList = getByShId(shId, branchId, type, roleCode, branchType);
 202:         // 会员等级按会员类型过滤：只保留“该类型 + 共用”；includeJobIds 用于回显存量不一致的当前等级
 203:         if (Objects.equals(type, 1) && memberType != null) {
 204:             Set<Integer> includeIds = includeJobIds == null ? Collections.emptySet()
 205:                     : includeJobIds.stream().filter(Objects::nonNull).collect(Collectors.toSet());
 206:             jobList = jobList.stream()
 207:                     .filter(e -> isLevelApplicableToMemberType(e.getMemberType(), memberType)
 208:                             || includeIds.contains(e.getId()))
 209:                     .collect(Collectors.toList());
 210:         }
 211: 
 212:         Map<String, Object> map = new HashMap<>();
 213:         map.put("list", jobList);
 214:         map.put("count", jobList.size());
 215:         return map;
 216:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.JobServiceImpl sig=getByShId(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L239-L266 incomingBranch=None
```java
 239:     private List<TKJob> getByShId(Integer shId, Integer branchId, Integer type,Integer roleCode,Integer branchType) {
 240:         ZPExample example = new ZPExample(TKJob.class);
 241:         Example.Criteria criteria = example.or().andEqualTo("shId", shId)
 242:                 .andEqualTo("deleted", 0);
 243:         if (roleCode != null) {
 244:             criteria.andEqualTo("roleCode", roleCode);
 245:         }
 246:         //如果职务类型不为空
 247:         if (type != null) {
 248:             criteria.andEqualTo("type", type);
 249:             //任职职务只有一套，数据库存储的branchId=0，通过branchType区分，一类是专委会类型的任职，一类是分会任职
 250:             if (type == 2) {
 251:                 //根据branchId查询分支机构类型
 252:                 if (branchType == null) {
 253:                     branchType = chamberBranchService.getBranchType(branchId);
 254:                 }
 255:                 if (branchType > 0) {
 256:                     criteria.andEqualTo("branchType", branchType);
 257:                 }
 258:                 branchId = 0;
 259:             }
 260:         }
 261:         branchId = branchId == null ? 0 : branchId;
 262:         criteria.andEqualTo("branchId", branchId);
 263: 
 264:         example.setOrderByClause("sort_order");
 265:         return jobMapper.selectByExample(example);
 266:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.JobServiceImpl sig=isLevelApplicableToMemberType(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L218-L226 incomingBranch=L203 if (Objects.equals(type,1) && memberType != null)
```java
 218:     /**
 219:      * 等级适用类型是否包含指定会员类型：1个人 2单位 3共用；为空视为共用（兼容未回填数据）
 220:      */
 221:     private boolean isLevelApplicableToMemberType(Integer levelMemberType, Integer memberType) {
 222:         if (levelMemberType == null || levelMemberType == 3) {
 223:             return true;
 224:         }
 225:         return Objects.equals(levelMemberType, memberType);
 226:     }
```

### [5] role=service depth=3 class=com.shy.db.service.impl.ChamberBranchServiceImpl sig=getBranchType(java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L422-L432 incomingBranch=L252 if (branchType == null)
```java
 422:     @Override
 423:     public Integer getBranchType(Integer branchId) {
 424:         if (branchId == null) {
 425:             return 0;
 426:         }
 427:         if (branchId == 0) {
 428:             return 1;
 429:         }
 430:         TkChamberBranch branch = getById(branchId);
 431:         return branch.getBranchType();
 432:     }
```

### [6] role=service depth=4 class=com.shy.db.service.impl.ChamberBranchServiceImpl sig=getById(java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L274-L277 incomingBranch=L252 if (branchType == null)
```java
 274:     @Override
 275:     public TkChamberBranch getById(Integer id) {
 276:         return chamberBranchMapper.selectByPrimaryKey(id);
 277:     }
```
