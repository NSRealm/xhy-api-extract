# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::b6a51cbe1da2e37f`
- routeId: `b6a51cbe1da2e37f`
- service: `xhy-api`
- complexity: `BRANCHED`
- methods: POST
- declaredPath: `/admin/signUp/updateFeeSort`
- resolvedPath: `/admin/signUp/updateFeeSort`
- controller: `AdminSignUpController`
- handlerSignature: `com.shy.admin.controller.AdminSignUpController#updateFeeSort(java.lang.Integer,java.lang.Long,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminSignUpController.java`
- handlerSummary: 修改费用排序
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | context | java.lang.Integer | False |  | tenant.shId |
| feeId | queryOrForm | java.lang.Long | True |  |  |
| sortOrder | queryOrForm | java.lang.Integer | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L2157`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_sign_up_fee
- tablesWritten: xhy_sign_up_fee

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_sign_up_fee | operation=feeMapper.selectByPrimaryKeyWithTenant(feeId,shId) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L2155 | via=dao-method-heuristic
- #2 | kind=write | sqlOp=DML | table=xhy_sign_up_fee | operation=feeMapper.batchUpdateSelective(feeList) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L2161 | via=dao-method-heuristic
- #3 | kind=read | sqlOp=SELECT | table=xhy_sign_up_fee | operation=feeMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L2150 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L2156 if (signUpFee == null) | snippet=new BizException("未找到费用信息！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L2157

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_sign_up_fee ← operation=feeMapper.batchUpdateSelective(feeList) callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L2161

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 0 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminSignUpController sig=updateFeeSort(java.lang.Integer,java.lang.Long,java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminSignUpController.java#L98-L104 incomingBranch=None
```java
  98:     @PostMapping("updateFeeSort")
  99:     @Operation(summary = "修改费用排序",parameters = {
 100:     })
 101:     public Object updateFeeSort(@RequestShId Integer shId, @RequestParam Long feeId, @RequestParam Integer sortOrder) {
 102:         signUpFeeService.updateFeeSort(shId, feeId, sortOrder);
 103:         return ResponseUtil.ok();
 104:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.SignUpFeeServiceImpl sig=updateFeeSort(java.lang.Integer,java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L2153-L2162 incomingBranch=None
```java
2153:     @Override
2154:     public void updateFeeSort(Integer shId, Long feeId, Integer sortOrder) {
2155:         XhySignUpFee signUpFee = shId == null ? null : feeMapper.selectByPrimaryKeyWithTenant(feeId, shId);
2156:         if (signUpFee == null) {
2157:             throw new BizException("未找到费用信息！");
2158:         }
2159:         List<XhySignUpFee> feeList = getFeeListByType(signUpFee.getSuId(), signUpFee.getFeeType());
2160:         arrangeSort(feeList, sortOrder, feeId);
2161:         feeMapper.batchUpdateSelective(feeList);
2162:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.SignUpFeeServiceImpl sig=getFeeListByType(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L2141-L2151 incomingBranch=None
```java
2141:     public List<XhySignUpFee> getFeeListByType(Long suId,Integer type) {
2142:         ZPExample example = new ZPExample(XhySignUpFee.class);
2143:         Example.Criteria criteria = example.or().andEqualTo("suId", suId).andEqualTo("deleted", 0);
2144:         if (type == 0) {
2145:             criteria.andEqualTo("feeType", 0);
2146:         } else {
2147:             criteria.andGreaterThan("feeType", 0);
2148:         }
2149:         example.setOrderByClause("sort_order, create_time desc");
2150:         return feeMapper.selectByExample(example);
2151:     }
```
