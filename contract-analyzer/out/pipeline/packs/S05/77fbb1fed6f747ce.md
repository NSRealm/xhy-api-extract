# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::77fbb1fed6f747ce`
- routeId: `77fbb1fed6f747ce`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/${minaCp.name}/wx/chamberAudit/detail`
- resolvedPath: `/mina/wx/chamberAudit/detail`
- controller: `WxChamberAuditController`
- handlerSignature: `com.shy.wx.controller.WxChamberAuditController#detail(java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxChamberAuditController.java`
- handlerSummary: 获取商会信息
- authLevel: `mina_bearer_or_legacy`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.mina-anonymous] 会员端 /mina/** 匿名准入；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| branchId | query | java.lang.Integer | False |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_member, xhy_user, zp_chamber_branch, zp_job
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByPrimaryKey(branchId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberAuditServiceImpl.java#L137 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=xhy_user | operation=chamberBranchMapper.getPresidentInfoByShId(chamberBranch.getShId(),branchIds) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberAuditServiceImpl.java#L140 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/TkChamberBranchMapper.xml#L33-54 | dynamicTags=foreach/if
- #3 | kind=read | sqlOp=SELECT | table=xhy_member | operation=chamberBranchMapper.getPresidentInfoByShId(chamberBranch.getShId(),branchIds) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberAuditServiceImpl.java#L140 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/TkChamberBranchMapper.xml#L33-54 | dynamicTags=foreach/if
- #4 | kind=read | sqlOp=SELECT | table=zp_job | operation=chamberBranchMapper.getPresidentInfoByShId(chamberBranch.getShId(),branchIds) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberAuditServiceImpl.java#L140 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/TkChamberBranchMapper.xml#L33-54 | dynamicTags=foreach/if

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
- 0, 445

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxChamberAuditController sig=detail(java.lang.Integer) file=xhy-api/src/main/java/com/shy/wx/controller/WxChamberAuditController.java#L40-L44 incomingBranch=None
```java
  40:     @GetMapping("detail")
  41:     @Operation(summary="获取商会信息")
  42:     public Object detail(Integer branchId) {
  43:         return ResponseUtil.ok(auditService.detail(branchId));
  44:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ChamberAuditServiceImpl sig=detail(java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberAuditServiceImpl.java#L132-L146 incomingBranch=None
```java
 132:     /**
 133:      * 获取分会详情
 134:      */
 135:     @Override
 136:     public TkChamberBranch detail(Integer branchId) {
 137:         TkChamberBranch chamberBranch = chamberBranchMapper.selectByPrimaryKey(branchId);
 138:         List<Integer> branchIds = new ArrayList<>(1);
 139:         branchIds.add(branchId);
 140:         List<Map<String, Object>> presidentMapList = chamberBranchMapper.getPresidentInfoByShId(chamberBranch.getShId(), branchIds);
 141:         if (presidentMapList.size() != 0) {
 142:             chamberBranch.setPresident(presidentMapList.get(0).get("username").toString());
 143:             chamberBranch.setPresidentUnit(presidentMapList.get(0).get("companyName").toString());
 144:         }
 145:         return chamberBranch;
 146:     }
```
