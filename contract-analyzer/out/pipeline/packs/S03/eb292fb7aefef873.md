# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::eb292fb7aefef873`
- routeId: `eb292fb7aefef873`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/minaAdmin/member/service/consultDetail`
- resolvedPath: `/minaAdmin/member/service/consultDetail`
- controller: `MinaMemberServiceController`
- handlerSignature: `com.shy.minaAdmin.controller.MinaMemberServiceController#consultDetail(java.lang.Integer,java.lang.Long,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaMemberServiceController.java`
- handlerSummary: 会员咨询详情
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [ratelimit.global-ip-uri] 全局 IP+URI 频控与官网关闭开关过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L45-L48`、`xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L33-L179`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L66`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L181`
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [param.request-user] @RequestUser 当前登录用户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L20`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestUserResolver.java#L31-L70`、`xhy-common/src/main/java/com/shy/common/annotation/RequestUser.java#L14-L23`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | context | java.lang.Integer | False |  | tenant.shId |
| id | query | java.lang.Long | True |  |  |
| userId | context | java.lang.Long | False |  | auth.user |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（8 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1087`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1089`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1092`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1087`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1089`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1092`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_form_field, xhy_member, xhy_member_user, xhy_process_group, xhy_process_group_user, xhy_user, zp_member_consult, zp_member_service, zp_member_service_type
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_member_consult | operation=memberConsultMapper.selectByPrimaryKey(id) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1085 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=zp_member_consult | operation=memberConsultMapper.selectByPrimaryKeyWithTenant(id,shId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1086 | via=dao-method-heuristic
- #3 | kind=read | sqlOp=SELECT | table=zp_member_service | operation=memberServiceMapper.selectByPrimaryKeyWithTenant(consult.getServiceId(),consult.getShId()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1088 | via=dao-method-heuristic
- #4 | kind=read | sqlOp=SELECT | table=zp_member_service_type | operation=serviceTypeMapper.selectByPrimaryKeyWithTenant(service.getServiceType(),service.getShId()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1091 | via=dao-method-heuristic
- #5 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByExample(example) | branch=L1130 if (Objects.equals(service.getReceptionistType(),3)) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L309 | via=SelectByExampleMapper.selectByExample
- #6 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #7 | kind=read | sqlOp=SELECT | table=xhy_process_group_user | operation=groupUserMapper.selectByExample(example) | branch=L600 if (Objects.equals(receptionistType,2)) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L321 | via=SelectByExampleMapper.selectByExample
- #8 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByExample(example) | branch=L605 if (Objects.equals(receptionistType,3)) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L222 | via=SelectByExampleMapper.selectByExample
- #9 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | branch=L605 if (Objects.equals(receptionistType,3)) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L64 | via=SelectByExampleMapper.selectByExample
- #10 | kind=read | sqlOp=SELECT | table=xhy_process_group | operation=groupMapper.selectByPrimaryKey(groupId) | branch=L919 if (service.getReceptionistType() == 2) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L869 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #11 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L1122 if (service.getFormId() > 0) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample
- #12 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null) | branch=L869 if (userType == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L870 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375 | dynamicTags=foreach/if
- #13 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null) | branch=L869 if (userType == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L870 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375 | dynamicTags=foreach/if
- #14 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null) | branch=L869 if (userType == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L871 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387 | dynamicTags=foreach/if
- #15 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null) | branch=L869 if (userType == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L871 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387 | dynamicTags=foreach/if
- #16 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null) | branch=L875 if (userType == 1) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L876 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387 | dynamicTags=foreach/if
- #17 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null) | branch=L875 if (userType == 1) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L876 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387 | dynamicTags=foreach/if
- #18 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null) | branch=L605 if (Objects.equals(receptionistType,3)) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L878 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375 | dynamicTags=foreach/if
- #19 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null) | branch=L605 if (Objects.equals(receptionistType,3)) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L878 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375 | dynamicTags=foreach/if

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(consult == null || Boolean.TRUE.equals(consult.getDeleted()),"咨询记录不存在！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1087
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(service == null,"服务窗口不存在，请确认提交信息是否正确！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1089
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(serviceType == null || Boolean.TRUE.equals(serviceType.getDeleted()),"服务类型不存在！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1092
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L596 if (Objects.equals(receptionistType,1) || Objects.equals(receptionistType,4)) | snippet=AssertUtils.error(!Objects.equals(consult.getReceiverId(),replyUserId),"当前咨询已不归您处理！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L597
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L600 if (Objects.equals(receptionistType,2)) | snippet=AssertUtils.error(CollUtil.isEmpty(groupReceiverIds) || !groupReceiverIds.contains(replyUserId),"当前咨询已不归您处理！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L602
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L605 if (Objects.equals(receptionistType,3)) | snippet=AssertUtils.error(CollUtil.isEmpty(companyContactUser) || !companyContactUser.contains(replyUserId),"当前咨询已不归您处理！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L607
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L441 if (company == null) | snippet=new ValidateException("未找到单位信息！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L442
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L450 if (memberList.isEmpty()) | snippet=new ValidateException("未找到单位的会员信息！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L451

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49
- ev#2 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#3 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#4 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=27 | reason=LLM 源码切片仅保留前 24/27 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- （tablesWritten 为空，无需 db_write 条目）

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 14 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.minaAdmin.controller.MinaMemberServiceController sig=consultDetail(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaMemberServiceController.java#L129-L134 incomingBranch=None
```java
 129:     @Operation(summary = "会员咨询详情")
 130:     @GetMapping("consultDetail")
 131:     public Object consultDetail(@RequestShId Integer shId, @RequestParam Long id, @RequestUser Long userId) {
 132:         ZpMemberConsult detail = memberServiceService.getConsultDetail(id, userId, shId);
 133:         return ResponseUtil.ok(detail);
 134:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.MemberServiceServiceImpl sig=getConsultDetail(java.lang.Long,java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1082-L1100 incomingBranch=None
```java
1082:     @Override
1083:     public ZpMemberConsult getConsultDetail(Long id, Long requestUserId, Integer shId) {
1084:         ZpMemberConsult consult = shId == null
1085:                 ? memberConsultMapper.selectByPrimaryKey(id)
1086:                 : memberConsultMapper.selectByPrimaryKeyWithTenant(id, shId);
1087:         AssertUtils.error(consult == null || Boolean.TRUE.equals(consult.getDeleted()), "咨询记录不存在！");
1088:         ZpMemberService service = memberServiceMapper.selectByPrimaryKeyWithTenant(consult.getServiceId(), consult.getShId());
1089:         AssertUtils.error(service == null, "服务窗口不存在，请确认提交信息是否正确！");
1090:         checkConsultDetailPermission(consult, service, requestUserId);
1091:         ZpMemberServiceType serviceType = serviceTypeMapper.selectByPrimaryKeyWithTenant(service.getServiceType(), service.getShId());
1092:         AssertUtils.error(serviceType == null || Boolean.TRUE.equals(serviceType.getDeleted()), "服务类型不存在！");
1093:         fillConsultInfo(consult, service, serviceType);
1094:         XhyUser user = userService.getById(consult.getUserId());
1095:         if (user != null) {
1096:             consult.setUsername(user.getUsername());
1097:             consult.setOwnAvatar(user.getOwnAvatar());
1098:         }
1099:         return consult;
1100:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.MemberServiceServiceImpl sig=checkConsultDetailPermission(com.shy.db.entity.ZpMemberConsult,com.shy.db.entity.ZpMemberService,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1102-L1107 incomingBranch=None
```java
1102:     private void checkConsultDetailPermission(ZpMemberConsult consult, ZpMemberService memberService, Long requestUserId) {
1103:         if (requestUserId == null || Objects.equals(consult.getUserId(), requestUserId)) {
1104:             return;
1105:         }
1106:         checkReplyPermission(consult, memberService, requestUserId);
1107:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.MemberServiceServiceImpl sig=fillConsultInfo(com.shy.db.entity.ZpMemberConsult,com.shy.db.entity.ZpMemberService,com.shy.db.entity.ZpMemberServiceType) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1109-L1143 incomingBranch=None
```java
1109:     private void fillConsultInfo(ZpMemberConsult consult, ZpMemberService service, ZpMemberServiceType serviceType) {
1110:         fillSubmitTimeInfo(service, LocalDateTime.now(SUBMIT_TIME_ZONE));
1111:         consult.setSubmitAllowed(service.getSubmitAllowed());
1112:         consult.setSubmitTimeText(service.getSubmitTimeText());
1113:         consult.setSubmitUnavailableReason(service.getSubmitUnavailableReason());
1114:         consult.setServiceLogo(service.getServiceLogo());
1115:         consult.setServiceName(serviceType.getName());
1116:         consult.setReceptionistType(service.getReceptionistType());
1117:         consult.setReceptionist(getReceptionist(service, consult));
1118:         consult.setReceptionistMobile(service.getMobile());
1119:         consult.setFormId(service.getFormId());
1120:         consult.setServiceTitle(service.getServiceTitle());
1121:         consult.setAllowMultiple(service.getAllowMultiple());
1122:         if (service.getFormId() > 0) {
1123:             //判断服务窗口是否有问卷表单
1124:             List<XhyFormField> fields = formService.getFields(service.getShId(), service.getFormId(), false);
1125:             consult.setHasForm(!fields.isEmpty());
1126:             consult.setQuestionnaireId(service.getFormId());
1127:         } else {
1128:             consult.setHasForm(false);
1129:         }
1130:         if (Objects.equals(service.getReceptionistType(), 3)) {
1131:             consult.setCompanyId(consult.getReceiverId());
1132:             XhyCompany company = companyService.findById(consult.getReceiverId(), false);
1133:             if (company != null) {
1134:                 consult.setCompanyName(company.getCompanyName());
1135:             }
1136:             Map<Long, XhyUser> receptionInfoMap = userQueryService.getReceptionInfoByCompanyIds(consult.getShId(), Collections.singletonList(consult.getReceiverId()));
1137:             XhyUser receptionUser = receptionInfoMap.get(consult.getReceiverId());
1138:             if (receptionUser != null) {
1139:                 consult.setReceptionUserId(receptionUser.getId());
1140:                 consult.setReceptionUserName(receptionUser.getUsername());
1141:             }
1142:         }
1143:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.UserServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116 incomingBranch=None
```java
 113:     @Override
 114:     public XhyUser getById(Long userId) {
 115:         return userQueryService.getById(userId);
 116:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.MemberServiceServiceImpl sig=checkReplyPermission(com.shy.db.entity.ZpMemberConsult,com.shy.db.entity.ZpMemberService,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L591-L609 incomingBranch=None
```java
 591:     private void checkReplyPermission(ZpMemberConsult consult, ZpMemberService memberService, Long replyUserId) {
 592:         if (replyUserId == null || memberService.getReceptionistType() == null) {
 593:             return;
 594:         }
 595:         Integer receptionistType = memberService.getReceptionistType();
 596:         if (Objects.equals(receptionistType, 1) || Objects.equals(receptionistType, 4)) {
 597:             AssertUtils.error(!Objects.equals(consult.getReceiverId(), replyUserId), "当前咨询已不归您处理！");
 598:             return;
 599:         }
 600:         if (Objects.equals(receptionistType, 2)) {
 601:             List<Long> groupReceiverIds = memberProcessGroupReadSpi.findGroupUserSubjectIds(consult.getShId(), consult.getReceiverId());
 602:             AssertUtils.error(CollUtil.isEmpty(groupReceiverIds) || !groupReceiverIds.contains(replyUserId), "当前咨询已不归您处理！");
 603:             return;
 604:         }
 605:         if (Objects.equals(receptionistType, 3)) {
 606:             List<Long> companyContactUser = MemberUserService.getCompanyContactUser(consult.getShId(), consult.getReceiverId());
 607:             AssertUtils.error(CollUtil.isEmpty(companyContactUser) || !companyContactUser.contains(replyUserId), "当前咨询已不归您处理！");
 608:         }
 609:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.MemberServiceServiceImpl sig=fillSubmitTimeInfo(com.shy.db.entity.ZpMemberService,java.time.LocalDateTime) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1348-L1361 incomingBranch=None
```java
1348:     private void fillSubmitTimeInfo(ZpMemberService service, LocalDateTime now) {
1349:         MemberServiceSubmitTimeConfig config = MemberServiceSubmitTimeConfig.parse(service.getSubmitTimeConfig());
1350:         service.setSubmitTimeText(config.describe());
1351:         String reason = "";
1352:         if (Boolean.TRUE.equals(service.getDeleted())) {
1353:             reason = "服务窗口不存在！";
1354:         } else if (!Boolean.TRUE.equals(service.getPublishStatus())) {
1355:             reason = "服务窗口已下线，暂不能提交咨询！";
1356:         } else if (!config.allows(now)) {
1357:             reason = "当前不在咨询提交时间内，请在开放时段提交！";
1358:         }
1359:         service.setSubmitAllowed(reason.isEmpty());
1360:         service.setSubmitUnavailableReason(reason);
1361:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.MemberServiceServiceImpl sig=getReceptionist(com.shy.db.entity.ZpMemberService,com.shy.db.entity.ZpMemberConsult) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L906-L924 incomingBranch=None
```java
 906:     private String getReceptionist(ZpMemberService service, ZpMemberConsult consult) {
 907:         String defaultName = "接待人";
 908:         //管理员或者挂载主体，此时receiverId 就是userId
 909:         if (service.getReceptionistType() == 1 || service.getReceptionistType() == 4) {
 910:             XhyUser user = userService.getById(consult.getReceiverId());
 911:             return user != null ? user.getUsername() : defaultName;
 912:         }
 913:         //单位会员，此时receiverId 为companyId，查找单位的联络人
 914:         if (service.getReceptionistType() == 3) {
 915:             XhyCompany company = companyService.findById(consult.getReceiverId(), false);
 916:             return company != null ? company.getCompanyName() : defaultName;
 917:         }
 918:         //处理用户组
 919:         if(service.getReceptionistType() == 2){
 920:             String groupName = memberProcessGroupReadSpi.getGroupName(consult.getReceiverId());
 921:             return groupName != null ? groupName : defaultName;
 922:         }
 923:         return defaultName;
 924:     }
```

### [9] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230 incomingBranch=L1122 if (service.getFormId() > 0)
```java
 226:     @Override
 227:     public List<XhyFormField> getFields(Integer shId, Long formId, Boolean onlyShow) {
 228:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
 229:         return formQueryService.getFields(shId, formId, onlyShow);
 230:     }
```

### [10] role=service depth=3 class=com.shy.db.service.impl.CompanyServiceImpl sig=findById(java.lang.Long,boolean) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L28-L31 incomingBranch=L1130 if (Objects.equals(service.getReceptionistType(),3))
```java
  28:     @Override
  29:     public XhyCompany findById(Long companyId, boolean withContent) {
  30:         return companyQueryService.findById(companyId, withContent);
  31:     }
```

### [11] role=service depth=3 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getReceptionInfoByCompanyIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L299-L311 incomingBranch=L1130 if (Objects.equals(service.getReceptionistType(),3))
```java
 299:     @Override
 300:     public Map<Long, XhyUser> getReceptionInfoByCompanyIds(Integer shId, List<Long> companyIds) {
 301:         if (CollUtil.isEmpty(companyIds)) {
 302:             return Collections.emptyMap();
 303:         }
 304:         ZPExample example = new ZPExample(XhyUser.class);
 305:         example.createCriteria().andIn("companyId", companyIds)
 306:                 .andEqualTo("deleted", 0)
 307:                 .andEqualTo("shId", shId)
 308:                 .andEqualTo("reception", true);
 309:         return userMapper.selectByExample(example).stream()
 310:                 .collect(Collectors.toMap(XhyUser::getCompanyId, e -> e, (e1, e2) -> e1));
 311:     }
```

### [12] role=service depth=3 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47 incomingBranch=None
```java
  41:     @Override
  42:     public XhyUser getById(Long userId) {
  43:         if (userId == null) {
  44:             return null;
  45:         }
  46:         return userMapper.selectByPrimaryKey(userId);
  47:     }
```

### [13] role=service depth=4 class=com.shy.db.member.spi.MemberProcessGroupReadSpiImpl sig=findGroupUserSubjectIds(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberProcessGroupReadSpiImpl.java#L29-L39 incomingBranch=L600 if (Objects.equals(receptionistType,2))
```java
  29:     @Override
  30:     public List<Long> findGroupUserSubjectIds(Integer shId, Long groupId) {
  31:         if (groupId == null) {
  32:             return Collections.emptyList();
  33:         }
  34:         List<XhyProcessGroupUser> groupUsers = processTemplateService.findByGroupId(shId, groupId);
  35:         if (groupUsers == null || groupUsers.isEmpty()) {
  36:             return Collections.emptyList();
  37:         }
  38:         return groupUsers.stream().map(XhyProcessGroupUser::getSubjectId).collect(Collectors.toList());
  39:     }
```

### [14] role=service depth=4 class=com.shy.db.service.impl.MemberUserServiceImpl sig=getCompanyContactUser(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L438-L460 incomingBranch=L605 if (Objects.equals(receptionistType,3))
```java
 438:     @Override
 439:     public List<Long> getCompanyContactUser(Integer shId, Long companyId) {
 440:         XhyCompany company = companyQueryService.findById(companyId);
 441:         if (company == null) {
 442:             throw new ValidateException("未找到单位信息！");
 443:         }
 444:         List<XhyUser> companyUser = userQueryService.getCompanyUser(shId, companyId, null);
 445:         List<Long> receptionIds = companyUser.stream().filter(XhyUser::getReception).map(XhyUser::getId).collect(Collectors.toList());
 446:         if (!receptionIds.isEmpty()) {
 447:             return receptionIds;
 448:         }
 449:         List<XhyMember> memberList = memberQueryService.getByCompanyId(shId, companyId);
 450:         if (memberList.isEmpty()) {
 451:             throw new ValidateException("未找到单位的会员信息！");
 452:         }
 453:         List<Long> memberIds = memberList.stream().map(XhyMember::getId).collect(Collectors.toList());
 454:         List<XhyUser> memberUsers = getByMemberIds(memberIds);
 455:         List<Long> contactIds = memberUsers.stream().filter(e -> e.getUserType() == 3).map(XhyUser::getId).collect(Collectors.toList());
 456:         if (contactIds.isEmpty()) {
 457:             contactIds = memberUsers.stream().map(XhyUser::getId).collect(Collectors.toList());
 458:         }
 459:         return contactIds;
 460:     }
```

### [15] role=service depth=4 class=com.shy.db.member.spi.MemberProcessGroupReadSpiImpl sig=getGroupName(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberProcessGroupReadSpiImpl.java#L41-L48 incomingBranch=L919 if (service.getReceptionistType() == 2)
```java
  41:     @Override
  42:     public String getGroupName(Long groupId) {
  43:         if (groupId == null) {
  44:             return null;
  45:         }
  46:         XhyProcessGroup group = processTemplateService.getGroupById(groupId);
  47:         return group != null ? group.getGroupName() : null;
  48:     }
```

### [16] role=service depth=4 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L75-L79 incomingBranch=L1122 if (service.getFormId() > 0)
```java
  75:     @Override
  76:     public List<XhyFormField> getFields(Integer shId, Long formId, Boolean onlyShow) {
  77:         // 与 FormServiceImpl#getFields(3 参) 一致：转发到 4 参重载
  78:         return getFields(shId, formId, onlyShow, null);
  79:     }
```

### [17] role=service depth=4 class=com.shy.db.service.CompanyQueryService sig=findById(java.lang.Long,boolean) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/CompanyQueryService.java#L24-L24 incomingBranch=L1130 if (Objects.equals(service.getReceptionistType(),3))
```java
  24:     XhyCompany findById(Long companyId, boolean withContent);
```

### [18] role=service depth=5 class=com.shy.db.service.impl.ProcessTemplateServiceImpl sig=findByGroupId(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L316-L322 incomingBranch=L600 if (Objects.equals(receptionistType,2))
```java
 316:     @Override
 317:     public List<XhyProcessGroupUser> findByGroupId(Integer shId, Long groupId){
 318:         ZPExample example = new ZPExample(XhyProcessGroupUser.class);
 319:         example.and().andEqualTo("shId", shId).andEqualTo("deleted", false)
 320:         .andEqualTo("groupId", groupId);
 321:         return groupUserMapper.selectByExample(example);
 322:     }
```

### [19] role=service depth=5 class=com.shy.db.service.CompanyQueryService sig=findById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/CompanyQueryService.java#L17-L17 incomingBranch=L605 if (Objects.equals(receptionistType,3))
```java
  17:     XhyCompany findById(Long companyId);
```

### [20] role=service depth=5 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getCompanyUser(java.lang.Integer,java.lang.Long,java.lang.String) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L213-L223 incomingBranch=L605 if (Objects.equals(receptionistType,3))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=5 class=com.shy.db.service.impl.MemberQueryServiceImpl sig=getByCompanyId(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L60-L65 incomingBranch=L605 if (Objects.equals(receptionistType,3))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=service depth=5 class=com.shy.db.service.impl.MemberUserServiceImpl sig=getByMemberIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L881-L884 incomingBranch=L605 if (Objects.equals(receptionistType,3))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=5 class=com.shy.db.service.impl.ProcessTemplateServiceImpl sig=getGroupById(java.lang.Long) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L867-L870 incomingBranch=L919 if (service.getReceptionistType() == 2)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=5 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L81-L98 incomingBranch=L1122 if (service.getFormId() > 0)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
