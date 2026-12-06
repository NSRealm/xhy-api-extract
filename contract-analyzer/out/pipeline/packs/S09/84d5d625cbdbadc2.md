# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::84d5d625cbdbadc2`
- routeId: `84d5d625cbdbadc2`
- service: `xhy-api`
- complexity: `BRANCHED`
- methods: POST
- declaredPath: `/admin/member/service/setQuality`
- resolvedPath: `/admin/member/service/setQuality`
- controller: `AdminMemberServiceController`
- handlerSignature: `com.shy.admin.controller.AdminMemberServiceController#reply(java.lang.Integer,java.lang.Long,java.lang.Boolean)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberServiceController.java`
- handlerSummary: 设置精选问答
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
| id | queryOrForm | java.lang.Long | True |  |  |
| isQuality | queryOrForm | java.lang.Boolean | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（2 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1193`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1195`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1193`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1195`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: zp_member_consult
- tablesWritten: zp_member_consult

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_member_consult | operation=memberConsultMapper.selectByPrimaryKey(consultId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1191 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=zp_member_consult | operation=memberConsultMapper.selectByPrimaryKeyWithTenant(consultId,shId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1192 | via=dao-method-heuristic
- #3 | kind=write | sqlOp=DML | table=zp_member_consult | operation=memberConsultMapper.updateByPrimaryKeySelective(consult) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1202 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(existing == null || Boolean.TRUE.equals(existing.getDeleted()),"咨询记录不存在！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1193
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1194 if (Boolean.TRUE.equals(isQuality)) | snippet=AssertUtils.error(existing.getLastReply() == null && StrUtil.isBlank(existing.getAnswer()),"暂无回复内容，不能设为精选问答！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1195

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 zp_member_consult ← operation=memberConsultMapper.updateByPrimaryKeySelective(consult) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1202

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 0 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminMemberServiceController sig=reply(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-api/src/main/java/com/shy/admin/controller/AdminMemberServiceController.java#L226-L232 incomingBranch=None
```java
 226:     @Operation(summary = "设置精选问答")
 227:     @PostMapping("/setQuality")
 228:     public ApiResult<String> reply(@RequestShId Integer shId, @RequestParam @Parameter(description = "咨询记录id") Long id,
 229:                            @RequestParam @Parameter(description = "是否精选问答") Boolean isQuality) {
 230:         memberServiceService.setQuality(id, isQuality, shId);
 231:         return ApiResult.ok();
 232:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.MemberServiceServiceImpl sig=setQuality(java.lang.Long,java.lang.Boolean,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1188-L1203 incomingBranch=None
```java
1188:     @Override
1189:     public void setQuality(Long consultId, Boolean isQuality, Integer shId) {
1190:         ZpMemberConsult existing = shId == null
1191:                 ? memberConsultMapper.selectByPrimaryKey(consultId)
1192:                 : memberConsultMapper.selectByPrimaryKeyWithTenant(consultId, shId);
1193:         AssertUtils.error(existing == null || Boolean.TRUE.equals(existing.getDeleted()), "咨询记录不存在！");
1194:         if (Boolean.TRUE.equals(isQuality)) {
1195:             AssertUtils.error(existing.getLastReply() == null && StrUtil.isBlank(existing.getAnswer()),
1196:                     "暂无回复内容，不能设为精选问答！");
1197:         }
1198:         ZpMemberConsult consult = new ZpMemberConsult();
1199:         consult.setId(consultId);
1200:         consult.setIsQuality(isQuality);
1201:         consult.setUpdateTime(new Date());
1202:         memberConsultMapper.updateByPrimaryKeySelective(consult);
1203:     }
```
