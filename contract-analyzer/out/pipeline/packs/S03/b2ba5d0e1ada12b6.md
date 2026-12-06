# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::b2ba5d0e1ada12b6`
- routeId: `b2ba5d0e1ada12b6`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/minaAdmin/user_apply_config/addApplyType`
- resolvedPath: `/minaAdmin/user_apply_config/addApplyType`
- controller: `MinaAdminMemberApplyConfigController`
- handlerSignature: `com.shy.minaAdmin.controller.MinaAdminMemberApplyConfigController#addApplyType(com.shy.db.entity.XhyMemberApplyType)`
- handlerFile: `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminMemberApplyConfigController.java`
- handlerSummary: 增加入会申请类型
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [ratelimit.global-ip-uri] 全局 IP+URI 频控与官网关闭开关过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L45-L48`、`xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L33-L179`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L66`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L181`
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [tenant.body-sh-id-rewrite] 管理端请求体 TenantShIdBody.shId 登录租户覆盖；evidence: `xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L24-L28`、`xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L24-L86`、`xhy-common/src/main/java/com/shy/common/dto/TenantShIdBody.java#L10-L18`、`xhy-common/src/main/java/com/shy/common/annotation/KeepBodyShId.java#L15-L19`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| applyType | body | com.shy.db.entity.XhyMemberApplyType | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（7 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L286`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L307`、`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L366`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_actor_type, xhy_form, xhy_form_field, xhy_form_page, xhy_member_apply_type, xhy_practitioner_type_config, zp_cert
- tablesWritten: xhy_form, xhy_form_field, xhy_form_page, xhy_member_apply_type

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=DML | table=xhy_member_apply_type | operation=memberApplyTypeMapper.insertSelective(applyType) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L221 | via=InsertSelectiveMapper.insertSelective
- #2 | kind=read | sqlOp=SELECT | table=xhy_member_apply_type | operation=memberApplyTypeMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L284 | via=dao-method-heuristic
- #3 | kind=read | sqlOp=SELECT | table=xhy_member_apply_type | operation=memberApplyTypeMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L252 | via=dao-method-heuristic
- #4 | kind=read | sqlOp=SELECT | table=xhy_member_apply_type | operation=memberApplyTypeMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L306 | via=dao-method-heuristic
- #5 | kind=read | sqlOp=SELECT | table=xhy_actor_type | operation=configMapper.getTypeInfo(practitionerType) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L98 | xmlEvidence=xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102
- #6 | kind=read | sqlOp=SELECT | table=xhy_practitioner_type_config | operation=configMapper.getTypeInfo(practitionerType) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L98 | xmlEvidence=xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102
- #7 | kind=read | sqlOp=SELECT | table=zp_cert | operation=configMapper.getTypeInfo(practitionerType) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L98 | xmlEvidence=xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102
- #8 | kind=read | sqlOp=SELECT | table=xhy_form | operation=formMapper.selectByPrimaryKey(formId) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L326 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #9 | kind=write | sqlOp=DML | table=xhy_form | operation=formMapper.insertSelective(form) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L166 | via=InsertSelectiveMapper.insertSelective
- #10 | kind=read | sqlOp=SELECT | table=xhy_form_page | operation=pageMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L995 | via=SelectByExampleMapper.selectByExample
- #11 | kind=write | sqlOp=DML | table=xhy_form_page | operation=pageMapper.batchInsertSelectiveWithoutGeneratedKeys(pageList) | branch=L214 if (!pageList.isEmpty()) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L215 | via=dao-method-heuristic
- #12 | kind=write | sqlOp=DML | table=xhy_form_field | operation=fieldMapper.batchInsertSelectiveWithoutGeneratedKeys(fieldList) | branch=L207 if (!fieldList.isEmpty()) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L208 | via=dao-method-heuristic
- #13 | kind=read | sqlOp=SELECT | table=xhy_actor_type | operation=actorTypeMapper.selectByPrimaryKeyWithTenant(typeId,shId) | branch=L94 if (shId != null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeServiceImpl.java#L87 | via=dao-method-heuristic
- #14 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L285 if (exist != null) | snippet=new ValidateException("请勿重复添加申请类型！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L286
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(applyType == null || applyType.getFormId() == 0,"未找到对应会员类型的申请表单！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L307
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(formId == null || formId <= 0,"未找到表单信息！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L366
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(form == null,"未找到表单信息！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L368
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L94 if (shId != null) | snippet=AssertUtils.error(typeId == null,"类型 id 不能为空！") | ev=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L315
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L94 if (shId != null) | snippet=AssertUtils.error(shId == null,"协会 id 不能为空！") | ev=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L316
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L94 if (shId != null) | snippet=AssertUtils.error(dbType == null,"类型不存在！") | ev=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L319
- #8 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49
- ev#2 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#3 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#4 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=28 | reason=LLM 源码切片仅保留前 24/28 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_member_apply_type ← operation=memberApplyTypeMapper.insertSelective(applyType) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L221
- 表 xhy_form ← operation=formMapper.insertSelective(form) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L166
- 表 xhy_form_page ← operation=pageMapper.batchInsertSelectiveWithoutGeneratedKeys(pageList) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L215；branch=L214 if (!pageList.isEmpty())
- 表 xhy_form_field ← operation=fieldMapper.batchInsertSelectiveWithoutGeneratedKeys(fieldList) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L208；branch=L207 if (!fieldList.isEmpty())

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 3 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.minaAdmin.controller.MinaAdminMemberApplyConfigController sig=addApplyType(com.shy.db.entity.XhyMemberApplyType) file=xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminMemberApplyConfigController.java#L118-L123 incomingBranch=None
```java
 118:     @PostMapping("addApplyType")
 119:     @Operation(summary = "增加入会申请类型")
 120:     public Object addApplyType(@RequestBody @Validated(Valid.Create.class) XhyMemberApplyType applyType){
 121:         userApplyConfigService.addApplyType(applyType);
 122:         return ResponseUtil.ok();
 123:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.UserApplyConfigServiceImpl sig=addApplyType(com.shy.db.entity.XhyMemberApplyType) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L213-L222 incomingBranch=None
```java
 213:     @Override
 214:     public void addApplyType(XhyMemberApplyType applyType) {
 215:         checkPractitionerType(applyType.getShId(), applyType.getPractitionerType());
 216:         applyType.setFormId(createPractitionerApplyForm(applyType.getShId(),applyType.getMemberType(),applyType.getPractitionerType()));
 217:         applyType.setCreateTime(new Date());
 218:         applyType.setUpdateTime(new Date());
 219:         // 根据 shId 维护独立排序序列，新增类型排在最后
 220:         applyType.setSortOrder(getNextSortOrder(applyType.getShId()));
 221:         memberApplyTypeMapper.insertSelective(applyType);
 222:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.UserApplyConfigServiceImpl sig=checkPractitionerType(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L277-L288 incomingBranch=None
```java
 277:     private void checkPractitionerType(Integer shId, Long practitionerType) {
 278:         if (practitionerType == null) {
 279:             practitionerType = 0L;
 280:         }
 281:         ZPExample example = new ZPExample(XhyMemberApplyType.class);
 282:         example.or().andEqualTo("shId", shId).andEqualTo("practitionerType", practitionerType)
 283:                 .andEqualTo("deleted", 0);
 284:         XhyMemberApplyType exist = memberApplyTypeMapper.selectByExampleLimitOne(example);
 285:         if (exist != null) {
 286:             throw new ValidateException("请勿重复添加申请类型！");
 287:         }
 288:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.UserApplyConfigServiceImpl sig=createPractitionerApplyForm(java.lang.Integer,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L290-L298 incomingBranch=None
```java
 290:     private Long createPractitionerApplyForm(Integer shId, Integer memberType, Long practitionerType) {
 291:         //获取默认申请表单
 292:         Long formId = getMemberApplyFormId(shId, memberType, 0L);
 293:         //获取从业类型
 294:         ActorTypeVo type = practitionerTypeService.getTypeInfo(practitionerType);
 295:         //复制表单
 296:         Integer flag = memberType == 1 ? SubjectEnum.PERSON_FIELD_FORM.getSubjectType() : SubjectEnum.COMPANY_FIELD_FORM.getSubjectType();
 297:         return formService.copyForm(formId, type.getTypeName(), flag, type.getFormId());
 298:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.UserApplyConfigServiceImpl sig=getNextSortOrder(java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L245-L257 incomingBranch=None
```java
 245:     /**
 246:      * 获取下一个排序号：同一商会(shId)下已存在最大 sortOrder + 1，若不存在则从 1 开始
 247:      */
 248:     private Integer getNextSortOrder(Integer shId) {
 249:         ZPExample example = new ZPExample(XhyMemberApplyType.class);
 250:         example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
 251:         example.setOrderByClause("sort_order desc, id desc");
 252:         XhyMemberApplyType last = memberApplyTypeMapper.selectByExampleLimitOne(example);
 253:         if (last == null || last.getSortOrder() == null) {
 254:             return 1;
 255:         }
 256:         return last.getSortOrder() + 1;
 257:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.UserApplyConfigServiceImpl sig=getMemberApplyFormId(java.lang.Integer,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L300-L309 incomingBranch=None
```java
 300:     @Override
 301:     public Long getMemberApplyFormId(Integer shId, Integer memberType, Long practitionerType) {
 302:         ZPExample example = new ZPExample(XhyMemberApplyType.class);
 303:         example.or().andEqualTo("shId", shId).andEqualTo("memberType", memberType)
 304:                 .andEqualTo("practitionerType",practitionerType)
 305:                 .andEqualTo("deleted", 0);
 306:         XhyMemberApplyType applyType = memberApplyTypeMapper.selectByExampleLimitOne(example);
 307:         AssertUtils.error(applyType == null || applyType.getFormId() == 0, "未找到对应会员类型的申请表单！");
 308:         return applyType.getFormId();
 309:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.PractitionerTypeServiceImpl sig=getTypeInfo(java.lang.Long) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L84-L87 incomingBranch=None
```java
  84:     @Override
  85:     public ActorTypeVo getTypeInfo(Long practitionerType) {
  86:         return getTypeInfo(practitionerType, null);
  87:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=copyForm(java.lang.Long,java.lang.String,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L360-L363 incomingBranch=None
```java
 360:     @Override
 361:     public Long copyForm(Long formId, String title, Integer flag, Long replaceForm) {
 362:         return doCopyForm(formId, title, flag, replaceForm);
 363:     }
```

### [9] role=service depth=4 class=com.shy.db.service.impl.PractitionerTypeServiceImpl sig=getTypeInfo(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L89-L99 incomingBranch=None
```java
  89:     @Override
  90:     public ActorTypeVo getTypeInfo(Long practitionerType, Integer shId) {
  91:         if (practitionerType == null) {
  92:             return null;
  93:         }
  94:         if (shId != null) {
  95:             // 先按租户确认类型归属；类型不存在/不属于当前租户时不返回配置
  96:             loadActorType(practitionerType, shId);
  97:         }
  98:         return configMapper.getTypeInfo(practitionerType);
  99:     }
```

### [10] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=doCopyForm(java.lang.Long,java.lang.String,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L365-L403 incomingBranch=None
```java
 365:     private Long doCopyForm(Long formId, String title, Integer flag, Long replaceForm) {
 366:         AssertUtils.error(formId == null || formId <= 0, "未找到表单信息！");
 367:         XhyForm form = getForm(formId);
 368:         AssertUtils.error(form == null, "未找到表单信息！");
 369:         Long formIdNew = createForm(form.getShId(), form.getPageShowStyle(), title);
 370:         List<XhyFormPage> pages = getPageList(form.getShId(), formId);
 371:         Map<Long, Long> pageMap = new HashMap<>();
 372:         Map<Long, Integer> pageFlagMap = new HashMap<>();
 373:         pages.forEach(e -> {
 374:             Long oldId = e.getId();
 375:             e.setFormId(formIdNew);
 376:             e.setId(SequenceUtils.getLongSequence());
 377:             e.setCreateTime(new Date());
 378:             e.setUpdateTime(new Date());
 379:             pageMap.put(oldId, e.getId());
 380:             pageFlagMap.put(e.getId(), e.getFlag());
 381:         });
 382:         batchInsertPage(pages);
 383: 
 384:         List<XhyFormField> fields = getFields(form.getShId(), formId, false);
 385: 
 386:         resetFields(formIdNew, pageMap, fields, null);
 387:         //移除特殊页字段
 388:         fields.removeIf(e -> flag != null && flag.equals(pageFlagMap.get(e.getPageId())));
 389:         //替换特殊页字段
 390:         if (replaceForm != null) {
 391:             List<XhyFormField> replaceFields = getFields(form.getShId(), replaceForm, true);
 392:             pages.forEach(e -> {
 393:                 if (flag != null && flag.equals(e.getFlag())) {
 394:                     resetFields(formIdNew, pageMap, replaceFields, e.getId());
 395:                 }
 396:             });
 397:             fields.addAll(replaceFields);
 398:         }
 399: 
 400:         batchInsertField(fields);
 401: 
 402:         return formIdNew;
 403:     }
```

### [11] role=service depth=5 class=com.shy.db.service.impl.PractitionerTypeServiceImpl sig=loadActorType(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L310-L321 incomingBranch=L94 if (shId != null)
```java
 310:     /**
 311:      * 读类型自身（{@code xhy_actor_type}）：配置行的 shId 与"登记表单主体枚举"都要用它。
 312:      * 类型不存在或不属于该协会时直接抛，避免跨租户写配置。
 313:      */
 314:     private XhyActorType loadActorType(Long typeId, Integer shId) {
 315:         AssertUtils.error(typeId == null, "类型 id 不能为空！");
 316:         AssertUtils.error(shId == null, "协会 id 不能为空！");
 317:         // 租户条件下推 SQL，不再先按主键取回后在内存比对 shId
 318:         XhyActorType dbType = actorTypeService.getById(typeId, shId);
 319:         AssertUtils.error(dbType == null, "类型不存在！");
 320:         return dbType;
 321:     }
```

### [12] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=getForm(java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L324-L327 incomingBranch=None
```java
 324:     @Override
 325:     public XhyForm getForm(Long formId) {
 326:         return formMapper.selectByPrimaryKey(formId);
 327:     }
```

### [13] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=createForm(java.lang.Integer,java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L163-L168 incomingBranch=None
```java
 163:     @Override
 164:     public Long createForm(Integer shId, Integer pageShowStyle, String title) {
 165:         XhyForm form = buildForm(shId, pageShowStyle, title);
 166:         formMapper.insertSelective(form);
 167:         return form.getId();
 168:     }
```

### [14] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=getPageList(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L989-L996 incomingBranch=None
```java
 989:     @Override
 990:     public List<XhyFormPage> getPageList(Integer shId, Long formId) {
 991:         ZPExample example = new ZPExample(XhyFormPage.class);
 992:         example.and().andEqualTo("shId", shId).andEqualTo("formId", formId)
 993:                 .andEqualTo("deleted", 0);
 994:         example.setOrderByClause("sort_order");
 995:         return pageMapper.selectByExample(example);
 996:     }
```

### [15] role=other depth=5 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=None
```java
  95:     /**
  96:      * 产生下一个ID
  97:      *
  98:      * @return long
  99:      */
 100:     public static synchronized long getLongSequence() {
 101:         long nowTime = getNowTime();
 102:         if (nowTime < lastStamp) {
 103:             throw new RuntimeException("Clock moved backwards.  Refusing to generate id");
 104:         }
 105: 
 106:         if (nowTime == lastStamp) {
 107:             // 相同毫秒内，序列号自增
 108:             sequence = (sequence + 1) & MAX_SEQUENCE;
 109:             // 同一毫秒的序列数已经达到最大
 110:             if (sequence == 0L) {
 111:                 nowTime = getNextMill();
 112:             }
 113:         } else {
 114:             // 不同毫秒内，序列号置为0
 115:             sequence = 0L;
 116:         }
 117: 
 118:         lastStamp = nowTime;
 119:         // 时间戳部分
 120:         return (nowTime - START_STAMP) << TIMESTAMP_LEFT
 121:                 // 应用标识部分
 122:                 | appId << APP_LEFT
 123:                 // 序列号部分
 124:                 | sequence;
 125:     }
```

### [16] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=batchInsertPage(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L212-L217 incomingBranch=None
```java
 212:     @Override
 213:     public void batchInsertPage(List<XhyFormPage> pageList) {
 214:         if (!pageList.isEmpty()) {
 215:             pageMapper.batchInsertSelectiveWithoutGeneratedKeys(pageList);
 216:         }
 217:     }
```

### [17] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230 incomingBranch=None
```java
 226:     @Override
 227:     public List<XhyFormField> getFields(Integer shId, Long formId, Boolean onlyShow) {
 228:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
 229:         return formQueryService.getFields(shId, formId, onlyShow);
 230:     }
```

### [18] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=resetFields(java.lang.Long,java.util.Map,java.util.List,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L405-L437 incomingBranch=None
```java
 405:     private void resetFields(Long formIdNew, Map<Long, Long> pageMap, List<XhyFormField> fields, Long pageId) {
 406:         Map<Long, Long> jumpMap = new HashMap<>();
 407:         fields.forEach(e -> {
 408:             Long id = e.getId();
 409:             e.setFormId(formIdNew);
 410:             e.setPageId(pageId != null ? pageId : pageMap.get(e.getPageId()));
 411:             e.setId(SequenceUtils.getLongSequence());
 412:             e.setCreateTime(new Date());
 413:             e.setUpdateTime(new Date());
 414:             jumpMap.put(id, e.getId());
 415:         });
 416:         fields.forEach(e -> {
 417:             if (CollUtil.isNotEmpty(e.getOption())) {
 418:                 e.getOption().forEach(o ->{
 419:                     //重置跳题id
 420:                     if (StringUtils.isNotBlank(o.getJ())) {
 421:                         String newJ = Arrays.stream(o.getJ().split(",")).map(j -> jumpMap.get(Long.parseLong(j)))
 422:                                 .filter(Objects::nonNull).map(String::valueOf).collect(Collectors.joining(","));
 423:                         o.setJ(newJ);
 424:                     }
 425:                     //重置page
 426:                     if (o.getPage() != null) {
 427:                         o.setPage(null);
 428:                     }
 429:                 });
 430:             }
 431:             //重置子表单
 432:             if(FormFieldTypeEnum.SUB_FORM.getCode().equals(e.getParamType()) && e.getRefForm() != null){
 433:                 Long subFormId = copyForm(e.getRefForm(), e.getFieldName() + "_复制");
 434:                 e.setRefForm(subFormId);
 435:             }
 436:         });
 437:     }
```

### [19] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=batchInsertField(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L205-L210 incomingBranch=None
```java
 205:     @Override
 206:     public void batchInsertField(List<XhyFormField> fieldList) {
 207:         if (!fieldList.isEmpty()) {
 208:             fieldMapper.batchInsertSelectiveWithoutGeneratedKeys(fieldList);
 209:         }
 210:     }
```

### [20] role=service depth=6 class=com.shy.db.service.impl.ActorTypeServiceImpl sig=getById(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeServiceImpl.java#L82-L90 incomingBranch=L94 if (shId != null)
```java
  82:     @Override
  83:     public XhyActorType getById(Long typeId, Integer shId) {
  84:         if (typeId == null || shId == null) {
  85:             return null;
  86:         }
  87:         XhyActorType dbType = actorTypeMapper.selectByPrimaryKeyWithTenant(typeId, shId);
  88:         // 已软删视为不存在，与单参 getById 口径一致
  89:         return dbType == null || Boolean.TRUE.equals(dbType.getDeleted()) ? null : dbType;
  90:     }
```

### [21] role=service depth=6 class=com.shy.db.service.impl.FormServiceImpl sig=buildForm(java.lang.Integer,java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L177-L187 incomingBranch=None
```java
 177:     private XhyForm buildForm(Integer shId, Integer pageShowStyle, String title) {
 178:         XhyForm form = new XhyForm();
 179:         form.setShId(shId);
 180:         form.setId(SequenceUtils.getLongSequence());
 181:         form.setCreateTime(new Date());
 182:         form.setPageShowStyle(pageShowStyle);
 183:         form.setTitle(title);
 184:         form.setUpdateTime(new Date());
 185:         form.setUseTo(1);
 186:         return form;
 187:     }
```

### [22] role=other depth=6 class=com.shy.common.util.SequenceUtils sig=getNowTime() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171 incomingBranch=None
```java
 169:     private static long getNowTime() {
 170:         return System.currentTimeMillis();
 171:     }
```

### [23] role=other depth=6 class=com.shy.common.util.SequenceUtils sig=getNextMill() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167 incomingBranch=L110 if (sequence == 0L)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=6 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L75-L79 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
