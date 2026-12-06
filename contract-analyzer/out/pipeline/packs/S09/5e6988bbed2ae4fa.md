# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::5e6988bbed2ae4fa`
- routeId: `5e6988bbed2ae4fa`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/admin/apply_user/export`
- resolvedPath: `/admin/apply_user/export`
- controller: `AdminMemberApplyController`
- handlerSignature: `com.shy.admin.controller.AdminMemberApplyController#export(com.shy.common.dto.ApplyUserDto,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberApplyController.java`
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
| applyUserDto | modelAttribute | com.shy.common.dto.ApplyUserDto | False |  |  |
| shId | context | java.lang.Integer | False |  | tenant.shId |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 3 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（7 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyExportServiceImpl.java#L54`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyExportServiceImpl.java#L61`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L307`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyExportServiceImpl.java#L54`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyExportServiceImpl.java#L61`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L307`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_form_answer, xhy_form_field, xhy_form_page, xhy_global_form_config, xhy_member_apply, xhy_member_apply_type, xhy_process, xhy_process_log, xhy_process_node, xhy_user, zp_chamber, zp_chamber_branch, zp_job, zp_pay_notify
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_member_apply_type | operation=memberApplyTypeMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L306 | via=dao-method-heuristic
- #2 | kind=read | sqlOp=SELECT | table=xhy_member_apply | operation=memberApplyMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L269 | via=SelectByExampleMapper.selectByExample
- #3 | kind=read | sqlOp=SELECT | table=zp_chamber | operation=chamberMapper.selectByPrimaryKey(shId) | branch=L357 if (needChamberName) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L358 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #4 | kind=read | sqlOp=SELECT | table=xhy_process | operation=processMapper.selectByExample(example) | branch=L247 if (applyUserDto.getNodeId() != null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessInstanceServiceImpl.java#L113 | via=SelectByExampleMapper.selectByExample
- #5 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L1004 | via=SelectByExampleMapper.selectByExample
- #6 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByExample(example) | branch=L383 if (queryUsers) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L191 | via=SelectByExampleMapper.selectByExample
- #7 | kind=read | sqlOp=SELECT | table=zp_pay_notify | operation=payNotifyMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyQueryServiceImpl.java#L56 | via=SelectByExampleMapper.selectByExample
- #8 | kind=read | sqlOp=SELECT | table=xhy_process_log | operation=processLogMapper.findNodeLogs(shId,processIds) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65 | dynamicTags=foreach
- #9 | kind=read | sqlOp=SELECT | table=xhy_process | operation=processLogMapper.findNodeLogs(shId,processIds) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65 | dynamicTags=foreach
- #10 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processLogMapper.findNodeLogs(shId,processIds) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65 | dynamicTags=foreach
- #11 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2953 | via=SelectByExampleMapper.selectByExample
- #12 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2936 | via=SelectByExampleMapper.selectByExample
- #13 | kind=read | sqlOp=SELECT | table=xhy_process | operation=processMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L103 | via=SelectByExampleMapper.selectByExample
- #14 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processNodeMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1429 | via=SelectByExampleMapper.selectByExample
- #15 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L169 | via=SelectByExampleMapper.selectByExample
- #16 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36 | via=SelectByExampleMapper.selectByExample
- #17 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample
- #18 | kind=read | sqlOp=SELECT | table=xhy_form_page | operation=pageMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L995 | via=SelectByExampleMapper.selectByExample
- #19 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L53 if (applyUserDto.getMemberType() == null) | snippet=new cn.hutool.core.exceptions.ValidateException("请选择申请类型！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyExportServiceImpl.java#L54
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(CollUtil.isEmpty(list),"暂无数据!") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyExportServiceImpl.java#L61
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(applyType == null || applyType.getFormId() == 0,"未找到对应会员类型的申请表单！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L307
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L249 if (CollUtil.isEmpty(processIds)) | snippet=new ValidateException("暂无记录") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L250
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L259 if (subjectIds.isEmpty()) | snippet=new ValidateException("暂无记录") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L260
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L5631 if (CollUtil.isNotEmpty(recordIds) && CollUtil.isEmpty(answersList)) | snippet=new ValidateException("暂无数据！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5632
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L113 if (needHead && headers == null && clazz == null) | snippet=new ValidateException("excel表头数据不能为空！") | ev=xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L114

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49
- ev#2 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#3 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#4 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=123 | reason=LLM 源码切片仅保留前 24/123 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- （tablesWritten 为空，无需 db_write 条目）

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 3 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminMemberApplyController sig=export(com.shy.common.dto.ApplyUserDto,java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminMemberApplyController.java#L47-L51 incomingBranch=None
```java
  47:     @GetMapping("/export")
  48:     public Object export(ApplyUserDto applyUserDto, @RequestShId Integer shId) {
  49:         applyUserDto.setShId(shId);
  50:         return ResponseUtil.ok(userApplyExportService.export(applyUserDto));
  51:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.UserApplyExportServiceImpl sig=export(com.shy.common.dto.ApplyUserDto) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyExportServiceImpl.java#L51-L98 incomingBranch=None
```java
  51:     @Override
  52:     public String export(ApplyUserDto applyUserDto) {
  53:         if (applyUserDto.getMemberType() == null) {
  54:             throw new cn.hutool.core.exceptions.ValidateException("请选择申请类型！");
  55:         }
  56:         Long formId = userApplyConfigService.getMemberApplyFormId(applyUserDto.getShId(), applyUserDto.getMemberType(), applyUserDto.getPractitionerType());
  57: 
  58:         applyUserDto.setNeedPage(false);
  59:         applyUserDto.setExportTitle("入会申请审核列表");
  60:         List<XhyMemberApply> list = userApplyService.getMemberApplies(applyUserDto);
  61:         AssertUtils.error(CollUtil.isEmpty(list), "暂无数据!");
  62: 
  63:         List<UserApplyExportBo> exportBos = buildApplyExportBos(list, applyUserDto.getShId());
  64:         List<Field> fieldList = Arrays.stream(ReflectUtil.getFields(UserApplyExportBo.class)).filter(f -> f.isAnnotationPresent(ExcelProperty.class))
  65:                 .collect(Collectors.toList());
  66: 
  67:         List<String> customerHeaders = fieldList.stream().map(e -> {
  68:             ExcelProperty annotation = e.getAnnotation(ExcelProperty.class);
  69:             return annotation.value()[0];
  70:         }).filter(Objects::nonNull).collect(Collectors.toList());
  71:         Map<Long, List<Object>> customerData = new HashMap<>();
  72:         for (UserApplyExportBo exportBo : exportBos) {
  73:             List<Object> data = fieldList.stream().map(f -> {
  74:                 f.setAccessible(true);
  75:                 try {
  76:                     Object object = f.get(exportBo);
  77:                     return object == null ? "-" : object.toString();
  78:                 } catch (Exception ignored) {
  79:                 }
  80:                 return "-";
  81:             }).collect(Collectors.toList());
  82: 
  83:             customerData.put(exportBo.getId(), data);
  84:         }
  85: 
  86:         List<Long> recordIds = list.stream().map(XhyMemberApply::getId).collect(Collectors.toList());
  87:         FormExportDto formExportDto = FormExportDto.builder()
  88:                 .shId(applyUserDto.getShId())
  89:                 .formId(formId)
  90:                 .recordIds(recordIds)
  91:                 .customerHeaders(customerHeaders)
  92:                 .customerData(customerData)
  93:                 .needAttachments(false)
  94:                 .needCommitInfo(false)
  95:                 .build();
  96: 
  97:         return formService.exportExcel(formExportDto);
  98:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.UserApplyConfigServiceImpl sig=getMemberApplyFormId(java.lang.Integer,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L300-L309 incomingBranch=None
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

### [4] role=service depth=2 class=com.shy.db.service.impl.UserApplyServiceImpl sig=getMemberApplies(com.shy.common.dto.ApplyUserDto) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L221-L273 incomingBranch=None
```java
 221:     @Override
 222:     public List<XhyMemberApply> getMemberApplies(ApplyUserDto applyUserDto) {
 223:         ZPExample example = new ZPExample(XhyMemberApply.class);
 224:         Example.Criteria criteria = example.or().andEqualTo("shId", applyUserDto.getShId())
 225:                 .andEqualTo("deleted", 0)
 226:                 .andEqualTo("applyType", applyUserDto.getApplyType());
 227: 
 228:         if (applyUserDto.getBranchId() != null) {
 229:             example.and().orEqualTo("branchId", applyUserDto.getBranchId()).orEqualTo("offerBranch", applyUserDto.getBranchId());
 230:         }
 231:         if (applyUserDto.getMemberType() != null) {
 232:             criteria.andEqualTo("memberType", applyUserDto.getMemberType())
 233:                     .andEqualTo("practitionerType", applyUserDto.getPractitionerType());
 234:         }
 235:         if (applyUserDto.getStartTime() != null) {
 236:             criteria.andBetween("auditTime", applyUserDto.getStartTime(), applyUserDto.getEndTime());
 237:         }
 238: 
 239:         if (applyUserDto.getAuditStatus() != null) {
 240:             if (applyUserDto.getAuditStatus() == 0 && (applyUserDto.getBranchId() == null || applyUserDto.getBranchId() == 0)) {
 241:                 criteria.andIn("applyStatus", Lists.newArrayList(ApplyStatusEnum.WAIT_CONFIRM_PAY.getStatus(),
 242:                         ApplyStatusEnum.WAIT_CHECK.getStatus(), ApplyStatusEnum.WAIT_VOTE.getStatus(),
 243:                         ApplyStatusEnum.PASS_CONFIRM_PAY.getStatus()));
 244:             }
 245:             criteria.andEqualTo("auditStatus", applyUserDto.getAuditStatus());
 246:         }
 247:         if (applyUserDto.getNodeId() != null) {
 248:             List<Long> processIds = processService.getProcessIdByNodeId(applyUserDto.getShId(), applyUserDto.getNodeId());
 249:             if (CollUtil.isEmpty(processIds)) {
 250:                 throw new ValidateException("暂无记录");
 251:             }
 252:             criteria.andIn("processId", processIds);
 253:         }
 254:         // 携带了关键字
 255:         if (StringUtils.isNotBlank(applyUserDto.getKeyword())) {
 256:             // 根据查询类型和关键字 查询主体id
 257:             List<Long> subjectIds = getSearchSubjectIds(applyUserDto.getShId(), applyUserDto.getMemberType(), applyUserDto.getKeyword());
 258:             // 如果subjectIds为空 直接返回
 259:             if (subjectIds.isEmpty()) {
 260:                 throw new ValidateException("暂无记录");
 261:             }
 262:             criteria.andIn("subjectId", subjectIds);
 263:         }
 264:         example.setOrderByClause("create_time desc");
 265: 
 266:         if (applyUserDto.getNeedPage()) {
 267:             PageHelper.startPage(applyUserDto.getPage(), applyUserDto.getLimit());
 268:         }
 269:         List<XhyMemberApply> list = memberApplyMapper.selectByExample(example);
 270: 
 271:         setOtherInfo(applyUserDto.getShId(), list, applyUserDto.getApplyType());
 272:         return list;
 273:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.UserApplyExportServiceImpl sig=buildApplyExportBos(java.util.List,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyExportServiceImpl.java#L133-L162 incomingBranch=None
```java
 133:     /**
 134:      * 构造导出excel对象
 135:      */
 136:     private List<UserApplyExportBo> buildApplyExportBos(List<XhyMemberApply> list, Integer shId) {
 137:         Map<Integer, String> branchMap = branchService.getBranchMap(shId, true);
 138:         return list.stream().map(e -> {
 139:             UserApplyExportBo bo = new UserApplyExportBo();
 140:             bo.setId(e.getId());
 141:             bo.setApplyJob(e.getApplyJobName());
 142:             bo.setApplyTime(DateUtils.formatDate(e.getCreateTime(), "yyyy-MM-dd HH:mm:ss"));
 143:             bo.setBranch(branchMap.getOrDefault(e.getBranchId(), ""));
 144:             bo.setApplySubject(e.getApplySubject());
 145:             bo.setOpUsername(e.getOpUsername());
 146:             bo.setMobile(e.getMobile());
 147:             if (e.getPayType() != null) {
 148:                 bo.setPayInfo(e.getPayActualFee() + "元（" + PayTypeEnum.getInstance(e.getPayType()).getDesc() + "）");
 149:                 bo.setPayStatus(e.getPayResult());
 150:             }
 151:             bo.setShareUser(e.getShareUsername());
 152:             if (e.getAuditTime() != null) {
 153:                 bo.setAuditTime(DateUtils.formatDate(e.getAuditTime(), "yyyy-MM-dd HH:mm:ss"));
 154:             }
 155:             if (e.getProcessUserBo() != null) {
 156:                 bo.setAuditUser(e.getProcessUserBo().getName());
 157:                 bo.setProcessStatus(e.getProcessUserBo().getProcessStatus() == 1 ? "通过" :
 158:                         (e.getProcessUserBo().getProcessStatus() == -1 ? "拒绝" : e.getProcessUserBo().getNodeName()));
 159:             }
 160:             return bo;
 161:         }).collect(Collectors.toList());
 162:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=exportExcel(com.shy.common.dto.export.FormExportDto) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5613-L5622 incomingBranch=None
```java
5613:     /**
5614:      * 导出表单数据
5615:      * @param formExportDto 导出参数dto
5616:      * @return url
5617:      */
5618:     @Override
5619:     public String exportExcel(FormExportDto formExportDto) {
5620:         FormExportResult result = formExportDataByPage(formExportDto);
5621:         return uploadToCos(formExportDto, result);
5622:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.ProcessServiceImpl sig=getProcessIdByNodeId(int,java.lang.Long) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessServiceImpl.java#L96-L99 incomingBranch=L247 if (applyUserDto.getNodeId() != null)
```java
  96:     @Override
  97:     public List<Long> getProcessIdByNodeId(int shId, Long nodeId) {
  98:         return processInstanceService.getProcessIdByNodeId(shId, nodeId);
  99:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.UserApplyServiceImpl sig=getSearchSubjectIds(java.lang.Integer,java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L368-L400 incomingBranch=L255 if (StringUtils.isNotBlank(applyUserDto.getKeyword()))
```java
 368:     /**
 369:      * 根据会员类型和关键字搜索对应主体
 370:      *
 371:      * @param shId       商会id
 372:      * @param memberType 会员类型
 373:      * @param keyword    关键字
 374:      * @return 主体id
 375:      */
 376:     private List<Long> getSearchSubjectIds(Integer shId, Integer memberType, String keyword) {
 377:         // 是否查询对应主体
 378:         boolean queryUsers = Objects.equals(memberType, 1) || memberType == null;
 379:         boolean queryCompanies = Objects.equals(memberType, 2) || memberType == null;
 380:         List<Long> subjectIds = new ArrayList<>();
 381: 
 382:         // 查询用户
 383:         if (queryUsers) {
 384:             // 有查询个人用户的 就用姓名和单位名称模糊匹配
 385:             subjectIds.addAll(userService.getIdsByUsername(shId, keyword));
 386:         }
 387:         // 查询单位
 388:         if (queryCompanies) {
 389:             // 查询单位是 先是单位名称匹配上的
 390:             subjectIds.addAll(companyService.getByCompanyName(shId, keyword)
 391:                     .stream()
 392:                     .map(XhyCompany::getId)
 393:                     .collect(Collectors.toList()));
 394:             // 然后查询满足姓名的单位管理员
 395:             List<Long> adminUserIds = userService.getIdsByUsername(shId, keyword);
 396:             subjectIds.addAll(companyService.getCompanyIdsByAdminIds(shId, adminUserIds));
 397:         }
 398: 
 399:         return subjectIds;
 400:     }
```

### [9] role=service depth=3 class=com.shy.db.service.impl.UserApplyServiceImpl sig=setOtherInfo(int,java.util.List,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L288-L366 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [10] role=service depth=3 class=com.shy.db.service.impl.ChamberBranchServiceImpl sig=getBranchMap(java.lang.Integer,boolean) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L351-L366 incomingBranch=None
```java
 351:     @Override
 352:     public Map<Integer, String> getBranchMap(Integer shId, boolean needChamberName) {
 353:         List<TkChamberBranch> chamberBranches = getChamberBranches(shId, null, null);
 354:         Map<Integer, String> map = chamberBranches
 355:                 .stream()
 356:                 .collect(Collectors.toMap(TkChamberBranch::getId, TkChamberBranch::getBranchName));
 357:         if (needChamberName) {
 358:             TkChamber chamber = chamberMapper.selectByPrimaryKey(shId);
 359:             String chamberName = StringUtils.isNotBlank(chamber.getShortName())
 360:                     ? chamber.getShortName() : chamber.getName();
 361:             map.put(0, chamberName);
 362:         } else {
 363:             map.put(0, "");
 364:         }
 365:         return map;
 366:     }
```

### [11] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=formExportDataByPage(com.shy.common.dto.export.FormExportDto) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5624-L5675 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [12] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=uploadToCos(com.shy.common.dto.export.FormExportDto,com.shy.common.entity.FormExportResult) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5580-L5587 incomingBranch=None
```java
5580:     private String uploadToCos(FormExportDto formExportDto, FormExportResult result) {
5581:         if (!result.isNeedAttachments()) {
5582:             byte[] bytes = FormExportUtils.writeFormExcel(result);
5583:             return cosClientUtils.uploadFile(bytes, formExportDto.getShId(), result.getTitle(), CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
5584:         } else {
5585:             return cosClientUtils.uploadZipCos(result.getShId(), formExportDto.getExportTitle(), Lists.newArrayList(result), formExportDto.getTaskId());
5586:         }
5587:     }
```

### [13] role=service depth=4 class=com.shy.db.service.impl.ProcessInstanceServiceImpl sig=getProcessIdByNodeId(int,java.lang.Long) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessInstanceServiceImpl.java#L109-L115 incomingBranch=L247 if (applyUserDto.getNodeId() != null)
```java
 109:     @Override
 110:     public List<Long> getProcessIdByNodeId(int shId, Long nodeId) {
 111:         ZPExample example = new ZPExample(XhyProcess.class);
 112:         example.and().andEqualTo("shId", shId).andEqualTo("nodeId", nodeId).andEqualTo("deleted", false);
 113:         List<XhyProcess> processList = processMapper.selectByExample(example);
 114:         return processList.stream().map(XhyProcess::getId).collect(Collectors.toList());
 115:     }
```

### [14] role=service depth=4 class=com.shy.db.service.impl.UserServiceImpl sig=getIdsByUsername(java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L177-L180 incomingBranch=L383 if (queryUsers)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [15] role=service depth=4 class=com.shy.db.service.impl.CompanyServiceImpl sig=getByCompanyName(java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L78-L81 incomingBranch=L388 if (queryCompanies)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [16] role=service depth=4 class=com.shy.db.service.impl.CompanyServiceImpl sig=getCompanyIdsByAdminIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L123-L126 incomingBranch=L388 if (queryCompanies)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [17] role=service depth=4 class=com.shy.db.service.impl.PayNotifyServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L744-L748 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=4 class=com.shy.db.process.pipeline.ProcessApplicationService sig=getCurOperateUserInfoBatch(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L494-L496 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=service depth=4 class=com.shy.db.service.impl.MemberServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L904-L907 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=4 class=com.shy.db.service.impl.CompanyServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L98-L101 incomingBranch=L302 if (applyType == 13)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=4 class=com.shy.db.service.impl.JobServiceImpl sig=getTitleMapByIds(java.util.List,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L997-L1005 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=service depth=4 class=com.shy.db.service.impl.MemberUserServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L144-L147 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=4 class=com.shy.db.service.impl.ChamberBranchServiceImpl sig=getChamberBranches(java.lang.Integer,java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L187-L190 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getAnswers(java.lang.Integer,java.lang.Long,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6105-L6108 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
