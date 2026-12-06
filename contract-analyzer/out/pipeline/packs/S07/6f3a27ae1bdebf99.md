# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::6f3a27ae1bdebf99`
- routeId: `6f3a27ae1bdebf99`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/admin/cert/noticeList`
- resolvedPath: `/admin/cert/noticeList`
- controller: `AdminCertController`
- handlerSignature: `com.shy.admin.controller.AdminCertController#noticeList(java.lang.Integer,java.util.Date,java.lang.Boolean,java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminCertController.java`
- handlerSummary: 首页待办，资质过期提醒列表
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
| endTime | query | java.util.Date | False |  |  |
| expired | query | java.lang.Boolean | False |  |  |
| certId | query | java.lang.Integer | False |  |  |
| keyword | query | java.lang.String | False |  |  |
| type | query | java.lang.Integer | False | 1 |  |
| page | query | java.lang.Integer | False | 1 |  |
| size | query | java.lang.Integer | False | 10 |  |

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
- tablesRead: xhy_company, xhy_member, xhy_user, zp_cert, zp_member_cert
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_member_cert | operation=memberCertMapper.getNoticeList(shId,endTime,expired,certId,keyword,type) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L1028 | xmlEvidence=xhy-biz/xhy-biz-cert/src/main/resources/com/shy/db/dao/ZpMemberCertMapper.xml#L39-79 | dynamicTags=if
- #2 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberCertMapper.getNoticeList(shId,endTime,expired,certId,keyword,type) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L1028 | xmlEvidence=xhy-biz/xhy-biz-cert/src/main/resources/com/shy/db/dao/ZpMemberCertMapper.xml#L39-79 | dynamicTags=if
- #3 | kind=read | sqlOp=SELECT | table=xhy_company | operation=memberCertMapper.getNoticeList(shId,endTime,expired,certId,keyword,type) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L1028 | xmlEvidence=xhy-biz/xhy-biz-cert/src/main/resources/com/shy/db/dao/ZpMemberCertMapper.xml#L39-79 | dynamicTags=if
- #4 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberCertMapper.getNoticeList(shId,endTime,expired,certId,keyword,type) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L1028 | xmlEvidence=xhy-biz/xhy-biz-cert/src/main/resources/com/shy/db/dao/ZpMemberCertMapper.xml#L39-79 | dynamicTags=if
- #5 | kind=read | sqlOp=SELECT | table=zp_cert | operation=memberCertMapper.getNoticeList(shId,endTime,expired,certId,keyword,type) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L1028 | xmlEvidence=xhy-biz/xhy-biz-cert/src/main/resources/com/shy/db/dao/ZpMemberCertMapper.xml#L39-79 | dynamicTags=if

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
- 0, 426, 445

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminCertController sig=noticeList(java.lang.Integer,java.util.Date,java.lang.Boolean,java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminCertController.java#L495-L505 incomingBranch=None
```java
 495:     @GetMapping("noticeList")
 496:     @Operation(summary = "首页待办，资质过期提醒列表")
 497:     public Object noticeList(@RequestShId Integer shId, @RequestParam(required = false) Date endTime, Boolean expired,
 498:                              Integer certId, String keyword, @RequestParam(defaultValue = "1") Integer type,
 499:                              @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
 500:         if (endTime == null) {
 501:             endTime = DateUtil.offsetDay(new Date(), 7);
 502:         }
 503:         Map<String, Object> res = certService.getNoticeList(shId, endTime, expired, page, size, certId, keyword, type);
 504:         return ResponseUtil.ok(res);
 505:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.CertServiceImpl sig=getNoticeList(java.lang.Integer,java.util.Date,java.lang.Boolean,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L349-L353 incomingBranch=None
```java
 349:     @Override
 350:     public Map<String, Object> getNoticeList(Integer shId, Date endTime, Boolean expired, Integer page, Integer size,
 351:                                              Integer certId, String keyword, Integer type) {
 352:         return memberCertService.getNoticeList(shId, endTime, expired, page, size, certId, keyword, type);
 353:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.MemberCertServiceImpl sig=getNoticeList(java.lang.Integer,java.util.Date,java.lang.Boolean,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L1019-L1033 incomingBranch=None
```java
1019:     @Override
1020:     public Map<String, Object> getNoticeList(Integer shId, Date endTime, Boolean expired, Integer page, Integer size,
1021:                                              Integer certId, String keyword, Integer type) {
1022:         if (StringUtils.isNotBlank(keyword)) {
1023:             keyword = "%" + keyword + "%";
1024:         } else {
1025:             keyword = null;
1026:         }
1027:         PageHelper.startPage(page, size);
1028:         List<ZpMemberCert> noticeList = memberCertMapper.getNoticeList(shId, endTime, expired, certId, keyword, type);
1029:         Map<String, Object> result = new HashMap<>(2);
1030:         result.put("total", ((int) PageInfo.of(noticeList).getTotal()));
1031:         result.put("list", noticeList);
1032:         return result;
1033:     }
```
