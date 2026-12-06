# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::51fffccdcda04cda`
- routeId: `51fffccdcda04cda`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/server/member/getMemberGuideRoleList`
- resolvedPath: `/server/member/getMemberGuideRoleList`
- controller: `MemberServer`
- handlerSignature: `com.shy.server.MemberServer#getMemberGuideRoleList(java.lang.Integer,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/server/MemberServer.java`
- handlerSummary: 
- authLevel: `public_ignore_path`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
- keyCrosscutting:
  - [auth.ignore-path] 安全链白名单（完全跳过认证与主体校验）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | query | java.lang.Integer | True |  |  |
| branchId | query | java.lang.Integer | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 |  | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
证据：
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_member, zp_job, zp_member_guide, zp_role
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_role | operation=memberGuideMapper.getDataRoles(shId,branchId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L543 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/TkMemberGuideMapper.xml#L258-281
- #2 | kind=read | sqlOp=SELECT | table=zp_job | operation=memberGuideMapper.getDataRoles(shId,branchId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L543 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/TkMemberGuideMapper.xml#L258-281
- #3 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberGuideMapper.getDataRoles(shId,branchId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L543 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/TkMemberGuideMapper.xml#L258-281
- #4 | kind=read | sqlOp=SELECT | table=zp_member_guide | operation=memberGuideMapper.getDataRoles(shId,branchId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L543 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/TkMemberGuideMapper.xml#L258-281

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
- 443, 445

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.server.MemberServer sig=getMemberGuideRoleList(java.lang.Integer,java.lang.Integer) file=xhy-api/src/main/java/com/shy/server/MemberServer.java#L67-L82 incomingBranch=None
```java
  67:     @GetMapping("/getMemberGuideRoleList")
  68:     public List<RoleBo> getMemberGuideRoleList(@RequestParam Integer shId, @RequestParam Integer branchId) {
  69:         List<ZpRole> roleList = memberGuideService.getDataRoles(shId, branchId);
  70:         List<RoleBo> roleBoList = new ArrayList<>();
  71:         if (roleList == null) {
  72:             return roleBoList;
  73:         }
  74:         for (ZpRole role : roleList) {
  75:             RoleBo roleBo = new RoleBo();
  76:             roleBo.setId(role.getId());
  77:             roleBo.setRoleName(role.getRoleName());
  78:             roleBo.setRoleCode(role.getRoleCode());
  79:             roleBoList.add(roleBo);
  80:         }
  81:         return roleBoList;
  82:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.MemberGuideServiceImpl sig=getDataRoles(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L541-L544 incomingBranch=None
```java
 541:     @Override
 542:     public List<ZpRole> getDataRoles(Integer shId, Integer branchId) {
 543:         return memberGuideMapper.getDataRoles(shId, branchId);
 544:     }
```
