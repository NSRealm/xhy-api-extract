# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::3fc0acb041efc04a`
- routeId: `3fc0acb041efc04a`
- service: `xhy-api`
- complexity: `SIMPLE_CRUD`
- methods: GET
- declaredPath: `/admin/chamber/getMBPayInfo`
- resolvedPath: `/admin/chamber/getMBPayInfo`
- controller: `AdminChamberController`
- handlerSignature: `com.shy.admin.controller.AdminChamberController#getMbPayInfo(java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminChamberController.java`
- handlerSummary: 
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
| tokenShId | context | java.lang.Integer | False |  | tenant.shId |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: zp_pay_mch
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_pay_mch | operation=payMchMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayMchServiceImpl.java#L39 | via=dao-method-heuristic
- #2 | kind=read | sqlOp=SELECT | table=zp_pay_mch | operation=payMchMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayMchServiceImpl.java#L186 | via=SelectByExampleMapper.selectByExample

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

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminChamberController sig=getMbPayInfo(java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminChamberController.java#L214-L218 incomingBranch=None
```java
 214:     @GetMapping("getMBPayInfo")
 215:     public Object getMbPayInfo(@RequestShId Integer tokenShId) {
 216:         MallBookPayMchVo mchVo = payMchService.getMBPayInfo(tokenShId);
 217:         return ResponseUtil.ok(mchVo);
 218:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.PayMchServiceImpl sig=getMBPayInfo(java.lang.Integer) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayMchServiceImpl.java#L128-L143 incomingBranch=None
```java
 128:     /**
 129:      * 获取分账账户信息
 130:      *
 131:      * @param shId 商会id
 132:      */
 133:     @Override
 134:     public MallBookPayMchVo getMBPayInfo(Integer shId) {
 135:         MallBookPayMchVo mchVo = new MallBookPayMchVo();
 136: 
 137:         TkPayMch mainAccount = getByShId(shId, 3);
 138:         List<TkPayMch> subAccounts = getMBSubAccounts(shId);
 139: 
 140:         mchVo.setMainAccount(mainAccount);
 141:         mchVo.setSubAccounts(subAccounts);
 142:         return mchVo;
 143:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.PayMchServiceImpl sig=getByShId(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayMchServiceImpl.java#L35-L40 incomingBranch=None
```java
  35:     @Override
  36:     public TkPayMch getByShId(Integer shId, Integer type) {
  37:         ZPExample example = new ZPExample(TkPayMch.class);
  38:         example.or().andEqualTo("shId", shId).andNotEqualTo("type", 4).andEqualTo("deleted", 0);
  39:         return payMchMapper.selectByExampleLimitOne(example);
  40:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.PayMchServiceImpl sig=getMBSubAccounts(java.lang.Integer) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayMchServiceImpl.java#L177-L187 incomingBranch=None
```java
 177:     /**
 178:      * 获取某个协会 所有的分账子商户
 179:      *
 180:      * @param shId 商会id
 181:      */
 182:     public List<TkPayMch> getMBSubAccounts(Integer shId) {
 183:         ZPExample example = new ZPExample(TkPayMch.class);
 184:         example.or().andEqualTo("shId", shId).andEqualTo("type", 4)
 185:                 .andEqualTo("deleted", 0);
 186:         return payMchMapper.selectByExample(example);
 187:     }
```
