# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::9cfe2baa505dfeb5`
- routeId: `9cfe2baa505dfeb5`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/memberFollow/type/create`
- resolvedPath: `/admin/memberFollow/type/create`
- controller: `AdminMemberFollowController`
- handlerSignature: `com.shy.admin.controller.AdminMemberFollowController#typeCreate(com.shy.db.entity.XhyMemberFollowType)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberFollowController.java`
- handlerSummary: 创建跟进类型
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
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
| followType | body | com.shy.db.entity.XhyMemberFollowType | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（1 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L614`、`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_static_form_field
- tablesWritten: xhy_form, xhy_form_field, xhy_member_follow_type

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=DML | table=xhy_member_follow_type | operation=memberFollowTypeMapper.insertSelective(followType) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L620 | via=InsertSelectiveMapper.insertSelective
- #2 | kind=write | sqlOp=DML | table=xhy_form | operation=formMapper.insertSelective(form) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L166 | via=InsertSelectiveMapper.insertSelective
- #3 | kind=write | sqlOp=DML | table=xhy_form_field | operation=fieldMapper.batchInsertSelectiveWithoutGeneratedKeys(fieldList) | branch=L207 if (!fieldList.isEmpty()) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L208 | via=dao-method-heuristic
- #4 | kind=read | sqlOp=SELECT | table=xhy_static_form_field | operation=staticFormFieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L309 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(followType.getShId() == null,"协会ID不能为空") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L614
- #2 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.MemberFollowServiceImpl | method=typeCreate(com.shy.db.entity.XhyMemberFollowType) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L611

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_member_follow_type ← operation=memberFollowTypeMapper.insertSelective(followType) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L620
- 表 xhy_form ← operation=formMapper.insertSelective(form) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L166
- 表 xhy_form_field ← operation=fieldMapper.batchInsertSelectiveWithoutGeneratedKeys(fieldList) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L208；branch=L207 if (!fieldList.isEmpty())

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 1 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminMemberFollowController sig=typeCreate(com.shy.db.entity.XhyMemberFollowType) file=xhy-api/src/main/java/com/shy/admin/controller/AdminMemberFollowController.java#L108-L113 incomingBranch=None
```java
 108:     @PostMapping("/type/create")
 109:     @Operation(summary = "创建跟进类型")
 110:     public Object typeCreate(@RequestBody @Validated(Valid.Create.class) XhyMemberFollowType followType) {
 111:         memberFollowService.typeCreate(followType);
 112:         return ResponseUtil.ok();
 113:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.MemberFollowServiceImpl sig=typeCreate(com.shy.db.entity.XhyMemberFollowType) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L611-L621 incomingBranch=None
```java
 611:     @Transactional(rollbackFor = Exception.class)
 612:     @Override
 613:     public void typeCreate(XhyMemberFollowType followType) {
 614:         AssertUtils.error(followType.getShId() == null, "协会ID不能为空");
 615:         //创建表单
 616:         Long formId = formService.initForm(followType.getShId(), SubjectEnum.FOLLOW_FORM, 1);
 617: 
 618:         followType.setFormId(formId);
 619:         followType.setId(SequenceUtils.getLongSequence());
 620:         memberFollowTypeMapper.insertSelective(followType);
 621:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=initForm(java.lang.Integer,com.shy.common.enums.SubjectEnum,java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L246-L254 incomingBranch=None
```java
 246:     @Override
 247:     public Long initForm(Integer shId, SubjectEnum subjectType, Integer pageShowStyle) {
 248:         Long formId = createForm(shId, pageShowStyle, subjectType.getDesc());
 249:         List<XhyFormField> fieldList = transStatic2Field(shId, subjectType, formId);
 250: 
 251:         batchInsertField(fieldList);
 252: 
 253:         return formId;
 254:     }
```

### [4] role=other depth=2 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=None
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

### [5] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=createForm(java.lang.Integer,java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L163-L168 incomingBranch=None
```java
 163:     @Override
 164:     public Long createForm(Integer shId, Integer pageShowStyle, String title) {
 165:         XhyForm form = buildForm(shId, pageShowStyle, title);
 166:         formMapper.insertSelective(form);
 167:         return form.getId();
 168:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=transStatic2Field(java.lang.Integer,com.shy.common.enums.SubjectEnum,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L262-L265 incomingBranch=None
```java
 262:     private List<XhyFormField> transStatic2Field(Integer shId, SubjectEnum subjectType, Long formId) {
 263:         List<XhyStaticFormField> staticFormFields = getStaticField(subjectType);
 264:         return transStatic2Field(shId, staticFormFields, formId, null);
 265:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=batchInsertField(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L205-L210 incomingBranch=None
```java
 205:     @Override
 206:     public void batchInsertField(List<XhyFormField> fieldList) {
 207:         if (!fieldList.isEmpty()) {
 208:             fieldMapper.batchInsertSelectiveWithoutGeneratedKeys(fieldList);
 209:         }
 210:     }
```

### [8] role=other depth=3 class=com.shy.common.util.SequenceUtils sig=getNowTime() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171 incomingBranch=None
```java
 169:     private static long getNowTime() {
 170:         return System.currentTimeMillis();
 171:     }
```

### [9] role=other depth=3 class=com.shy.common.util.SequenceUtils sig=getNextMill() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167 incomingBranch=L110 if (sequence == 0L)
```java
 161:     private static long getNextMill() {
 162:         long mill = getNowTime();
 163:         while (mill <= lastStamp) {
 164:             mill = getNowTime();
 165:         }
 166:         return mill;
 167:     }
```

### [10] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=buildForm(java.lang.Integer,java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L177-L187 incomingBranch=None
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

### [11] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getStaticField(com.shy.common.enums.SubjectEnum) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L305-L310 incomingBranch=None
```java
 305:     @Override
 306:     public List<XhyStaticFormField> getStaticField(SubjectEnum subjectType) {
 307:         ZPExample example = new ZPExample(XhyStaticFormField.class);
 308:         Example.Criteria criteria = example.and().andEqualTo("subjectType", subjectType.getSubjectType());
 309:         return staticFormFieldMapper.selectByExample(example);
 310:     }
```

### [12] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=transStatic2Field(java.lang.Integer,java.util.List,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L267-L303 incomingBranch=None
```java
 267:     /**
 268:      * 把模板字段（静态字段池或调用方直接传入的模板）转成表单字段。
 269:      * 参数化改造：原 {@link #transStatic2Field(Integer, SubjectEnum, Long)} 只换成"先取字段池、再委派到这里"，
 270:      * 字段复制、雪花 id、跳题映射等逻辑一字未改，保证 initForm 既有调用路径行为不变。
 271:      *
 272:      * @param staticFormFields 模板字段清单
 273:      * @param formId           目标表单 id
 274:      * @param pageId           目标页 id；为 null 时不设置（保持 initForm 原有行为——不落页、
 275:      *                         由 xhyForm 按需使用默认页），非 null 时必须落库（XhyFormField.pageId 是 @NotNull）
 276:      */
 277:     private List<XhyFormField> transStatic2Field(Integer shId, List<XhyStaticFormField> staticFormFields, Long formId,
 278:                                                 Long pageId) {
 279:         List<XhyFormField> fieldList = new ArrayList<>(8);
 280: 
 281:         Map<Integer, String> jumpMap = new HashMap<>(0);
 282:         //倒序排列，先生成要跳转的题目
 283:         staticFormFields = staticFormFields.stream().sorted(Comparator.comparingInt(XhyStaticFormField::getSortOrder).reversed()).collect(Collectors.toList());
 284:         for (XhyStaticFormField staticFormField : staticFormFields) {
 285:             XhyFormField field = new XhyFormField();
 286:             BeanUtils.copyProperties(staticFormField, field);
 287:             field.setParamType(staticFormField.getParamType());
 288:             field.setShId(shId);
 289:             field.setId(SequenceUtils.getLongSequence());
 290:             field.setFormId(formId);
 291:             if (pageId != null) {
 292:                 field.setPageId(pageId);
 293:             }
 294:             field.setCreateTime(new Date());
 295:             field.setUpdateTime(new Date());
 296:             field.setFormParamLimit(staticFormField.getFormParamLimit());
 297:             jumpMap.put(staticFormField.getSortOrder(), field.getId().toString());
 298:             field.setOption(dealOptions(staticFormField.getOption(), jumpMap));
 299: 
 300:             fieldList.add(field);
 301:         }
 302:         return fieldList;
 303:     }
```

### [13] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=dealOptions(java.util.List,java.util.Map) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L312-L322 incomingBranch=None
```java
 312:     private List<FormOption> dealOptions(List<FormOption> options, Map<Integer, String> jumpMap) {
 313:         if (CollUtil.isEmpty(options)) {
 314:             return options;
 315:         }
 316:         options.forEach(e ->{
 317:             if (StringUtils.isNotBlank(e.getJ())) {
 318:                 e.setJ(jumpMap.get(Integer.parseInt(e.getJ())));
 319:             }
 320:         });
 321:         return options;
 322:     }
```
