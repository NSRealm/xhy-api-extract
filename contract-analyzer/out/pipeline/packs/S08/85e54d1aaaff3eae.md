# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::85e54d1aaaff3eae`
- routeId: `85e54d1aaaff3eae`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/expertApplyType/saveDocTemplate`
- resolvedPath: `/admin/expertApplyType/saveDocTemplate`
- controller: `AdminExpertApplyTypeController`
- handlerSignature: `com.shy.admin.controller.AdminExpertApplyTypeController#saveDocTemplate(com.shy.common.auth.entity.XhyPrincipal,java.lang.Long,java.lang.String)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminExpertApplyTypeController.java`
- handlerSummary: 上传该类型的申请表模板（传模板文件地址，文件先由上传链路落到 COS）
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.login-info] @LoginInfo 完整登录主体 XhyPrincipal 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L21`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/LoginInfoResolver.java#L30-L57`、`xhy-common/src/main/java/com/shy/common/annotation/LoginInfo.java#L14-L18`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| principal | context | com.shy.common.auth.entity.XhyPrincipal | False |  | auth.loginInfo |
| actorTypeId | queryOrForm | java.lang.Long | True |  |  |
| docTemplate | queryOrForm | java.lang.String | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（16 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L204`、`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L205`、`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L208`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L204`、`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L205`、`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L208`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_actor_type, xhy_actor_type_ref, xhy_apply_field, xhy_expert_apply_type, xhy_form_field, xhy_form_page, xhy_global_form_config, zp_expert_apply
- tablesWritten: xhy_expert_apply_type

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_expert_apply_type | operation=expertApplyTypeMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L269 | via=SelectByExampleMapper.selectByExample
- #2 | kind=read | sqlOp=SELECT | table=zp_expert_apply | operation=expertApplyMapper.selectCountByExample(applyExample) | branch=L141 if (!DEFAULT_ACTOR_TYPE_ID.equals(exist.getActorTypeId())) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L149 | via=SelectCountByExampleMapper.selectCountByExample
- #3 | kind=write | sqlOp=DML | table=xhy_expert_apply_type | operation=expertApplyTypeMapper.updateByPrimaryKeySelective(applyType) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L162 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #4 | kind=read | sqlOp=SELECT | table=xhy_expert_apply_type | operation=expertApplyTypeMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L85 | via=SelectByExampleMapper.selectByExample
- #5 | kind=read | sqlOp=SELECT | table=xhy_actor_type_ref | operation=actorTypeRefMapper.selectSubjectIdsByType(shId,subjectType,typeId) | branch=L141 if (!DEFAULT_ACTOR_TYPE_ID.equals(exist.getActorTypeId())) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L115 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyActorTypeRefMapper.xml#L44-51
- #6 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | branch=L158 if (StringUtils.isNotBlank(applyType.getDocTemplate())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #7 | kind=read | sqlOp=SELECT | table=xhy_apply_field | operation=applyFieldMapper.selectByExample(example) | branch=L158 if (StringUtils.isNotBlank(applyType.getDocTemplate())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2236 | via=SelectByExampleMapper.selectByExample
- #8 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L158 if (StringUtils.isNotBlank(applyType.getDocTemplate())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487 | via=SelectByExampleMapper.selectByExample
- #9 | kind=read | sqlOp=SELECT | table=xhy_form_page | operation=pageMapper.selectByExample(example) | branch=L158 if (StringUtils.isNotBlank(applyType.getDocTemplate())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L995 | via=SelectByExampleMapper.selectByExample
- #10 | kind=read | sqlOp=SELECT | table=xhy_actor_type | operation=actorTypeMapper.selectByPrimaryKey(typeId) | branch=L158 if (StringUtils.isNotBlank(applyType.getDocTemplate())) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeServiceImpl.java#L77 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #11 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L158 if (StringUtils.isNotBlank(applyType.getDocTemplate())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(StringUtils.isBlank(docTemplate),"请先上传模板文件") | ev=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L204
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(actorTypeId == null,"请选择专家类型") | ev=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L205
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(exist == null,"未找到专家类型！") | ev=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L208
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(applyType == null || applyType.getId() == null,"未找到专家类型！") | ev=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L128
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(exist == null,"未找到专家类型！") | ev=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L131
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L137 if (Boolean.TRUE.equals(applyType.getDeleted())) | snippet=AssertUtils.error(isDefault,"默认专家类型无法删除！") | ev=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L139
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L141 if (!DEFAULT_ACTOR_TYPE_ID.equals(exist.getActorTypeId())) | snippet=AssertUtils.error(CollUtil.isNotEmpty(subjectIds),"该专家类型下已有专家，不能删除，请改为停用！") | ev=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L144
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L141 if (!DEFAULT_ACTOR_TYPE_ID.equals(exist.getActorTypeId())) | snippet=AssertUtils.error(applyCount > 0,"该专家类型下已有专家申请记录，不能删除，请改为停用！") | ev=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L150
- #9 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L154 if (Boolean.FALSE.equals(applyType.getEnable())) | snippet=AssertUtils.error(isDefault,"默认专家类型无法停用！") | ev=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L156
- #10 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L158 if (StringUtils.isNotBlank(applyType.getDocTemplate())) | snippet=AssertUtils.error(fileBytes == null || fileBytes.length == 0,"模板文件下载失败或文件为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1820
- #11 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L158 if (StringUtils.isNotBlank(applyType.getDocTemplate())) | snippet=new ValidateException("模板字段校验失败，请检查模板文件",exception) | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1825
- #12 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L1828 if (!usedIds.isEmpty()) | snippet=new ValidateException("模板里的占位符找不到对应字段：" + usedIds.stream().map(String::valueOf).collect(Collectors.joining("、")) + "。请确认模板与该专家类型的资料字段一致后重新上传") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1829
- #13 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L158 if (StringUtils.isNotBlank(applyType.getDocTemplate())) | snippet=exception | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1920
- #14 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L158 if (StringUtils.isNotBlank(applyType.getDocTemplate())) | snippet=new ValidateException("模板字段校验失败，请检查模板文件",exception) | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1922
- #15 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L571 if (StringUtils.isBlank(filePath)) | snippet=new ValidateException("获取图片字节数组失败！") | ev=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L572
- #16 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L158 if (StringUtils.isNotBlank(applyType.getDocTemplate())) | snippet=AssertUtils.error(depth > 16,"子表单层级过深") | ev=xhy-common/src/main/java/com/shy/common/util/FormTemplateCopyUtils.java#L224
- #17 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L72 if (bodyElement instanceof XWPFParagraph) | snippet=AssertUtils.error(targetId != null && targetId < 0,"模板字段旧ID存在歧义：" + sourceId + "，请改用对应表单的当前字段ID") | ev=xhy-common/src/main/java/com/shy/common/util/FormTemplateCopyUtils.java#L119

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49
- ev#2 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#3 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#4 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=52 | reason=LLM 源码切片仅保留前 24/52 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_expert_apply_type ← operation=expertApplyTypeMapper.updateByPrimaryKeySelective(applyType) callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L162

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 8 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminExpertApplyTypeController sig=saveDocTemplate(com.shy.common.auth.entity.XhyPrincipal,java.lang.Long,java.lang.String) file=xhy-api/src/main/java/com/shy/admin/controller/AdminExpertApplyTypeController.java#L61-L67 incomingBranch=None
```java
  61:     @PostMapping("saveDocTemplate")
  62:     @Operation(summary = "上传该类型的申请表模板（传模板文件地址，文件先由上传链路落到 COS）")
  63:     public Object saveDocTemplate(@LoginInfo XhyPrincipal principal, @RequestParam Long actorTypeId,
  64:                                  @RequestParam String docTemplate) {
  65:         expertApplyTypeService.saveDocTemplate(principal.getShId(), actorTypeId, docTemplate);
  66:         return ResponseUtil.ok();
  67:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ExpertApplyTypeServiceImpl sig=saveDocTemplate(java.lang.Integer,java.lang.Long,java.lang.String) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L199-L214 incomingBranch=None
```java
 199:     /**
 200:      * 存该专家类型的申请表模板。与 {@link #update} 一样不开事务：占位符校验要下载模板文件（COS 调用）。
 201:      */
 202:     @Override
 203:     public void saveDocTemplate(Integer shId, Long actorTypeId, String docTemplate) {
 204:         AssertUtils.error(StringUtils.isBlank(docTemplate), "请先上传模板文件");
 205:         AssertUtils.error(actorTypeId == null, "请选择专家类型");
 206:         // 按人员类型 id 定位配置行：调用方手上只有人员类型 id，配置行 id 是列表自己的东西
 207:         XhyExpertApplyType exist = findByActorTypeId(shId, actorTypeId);
 208:         AssertUtils.error(exist == null, "未找到专家类型！");
 209:         XhyExpertApplyType update = new XhyExpertApplyType();
 210:         update.setId(exist.getId());
 211:         update.setDocTemplate(docTemplate);
 212:         // 复用改名/启停那一套：协会与关联类型回写成库里的值，模板走占位符校验
 213:         update(shId, update);
 214:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ExpertApplyTypeServiceImpl sig=findByActorTypeId(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L260-L271 incomingBranch=None
```java
 260:     /**
 261:      * 按人员类型 id 查该协会的专家类型配置行（未软删）；没有则返回 null。
 262:      * <p>
 263:      * 人员类型 id 是这条业务线的通用键（申请、导出、小程序、字段替换都用它），
 264:      * 配置行 id 只有列表页自己知道，所以对外一律按前者定位。
 265:      */
 266:     private XhyExpertApplyType findByActorTypeId(Integer shId, Long actorTypeId) {
 267:         ZPExample example = new ZPExample(XhyExpertApplyType.class);
 268:         example.or().andEqualTo("shId", shId).andEqualTo("actorTypeId", actorTypeId).andEqualTo("deleted", 0);
 269:         List<XhyExpertApplyType> list = expertApplyTypeMapper.selectByExample(example);
 270:         return list == null || list.isEmpty() ? null : list.get(0);
 271:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.ExpertApplyTypeServiceImpl sig=update(java.lang.Integer,com.shy.db.entity.XhyExpertApplyType) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L120-L163 incomingBranch=None
```java
 120:     /**
 121:      * 改类型名称 / 启停 / 软删 / 存模板。
 122:      * <p>
 123:      * <b>不开事务</b>：模板占位符校验要下载模板文件（COS 调用），按"外部调用不进事务"的约定放在写库之前，
 124:      * 写库本身只有一条 UPDATE，不需要事务包裹。
 125:      */
 126:     @Override
 127:     public void update(Integer shId, XhyExpertApplyType applyType) {
 128:         AssertUtils.error(applyType == null || applyType.getId() == null, "未找到专家类型！");
 129:         // 按 (协会, id) 查：只传 id 会改到别的协会的行
 130:         XhyExpertApplyType exist = getById(shId, applyType.getId());
 131:         AssertUtils.error(exist == null, "未找到专家类型！");
 132:         // 协会与关联的人员类型创建后不可改：改了等于换一种人，已有专家与资料全部错位
 133:         applyType.setShId(exist.getShId());
 134:         applyType.setActorTypeId(exist.getActorTypeId());
 135: 
 136:         boolean isDefault = DEFAULT_ACTOR_TYPE_ID.equals(exist.getActorTypeId());
 137:         if (Boolean.TRUE.equals(applyType.getDeleted())) {
 138:             // 只有默认专家类型不可删：它是"不额外增加类型"的兜底项
 139:             AssertUtils.error(isDefault, "默认专家类型无法删除！");
 140:             // 有专家或申请记录的类型不能删：删除会让这些数据失去类型归属，只能停用
 141:             if (!DEFAULT_ACTOR_TYPE_ID.equals(exist.getActorTypeId())) {
 142:                 List<Long> subjectIds = actorTypeRefService.listSubjectIdsByType(exist.getShId(),
 143:                         SUBJECT_TYPE_PERSON, exist.getActorTypeId());
 144:                 AssertUtils.error(CollUtil.isNotEmpty(subjectIds), "该专家类型下已有专家，不能删除，请改为停用！");
 145:                 ZPExample applyExample = new ZPExample(ZpExpertApply.class);
 146:                 applyExample.or().andEqualTo("shId", exist.getShId())
 147:                         .andEqualTo("actorTypeId", exist.getActorTypeId())
 148:                         .andEqualTo("deleted", false);
 149:                 long applyCount = expertApplyMapper.selectCountByExample(applyExample);
 150:                 AssertUtils.error(applyCount > 0, "该专家类型下已有专家申请记录，不能删除，请改为停用！");
 151:             }
 152:             log.info("删除空专家类型。shId={}, actorTypeId={}", exist.getShId(), exist.getActorTypeId());
 153:         }
 154:         if (Boolean.FALSE.equals(applyType.getEnable())) {
 155:             // 默认类型被停用会让存量专家从所有 tab 消失，申请页也没有兜底选项
 156:             AssertUtils.error(isDefault, "默认专家类型无法停用！");
 157:         }
 158:         if (StringUtils.isNotBlank(applyType.getDocTemplate())) {
 159:             validateDocTemplate(exist, applyType.getDocTemplate());
 160:         }
 161:         applyType.setUpdateTime(new Date());
 162:         expertApplyTypeMapper.updateByPrimaryKeySelective(applyType);
 163:     }
```

### [5] role=service depth=3 class=com.shy.db.service.impl.ExpertApplyTypeServiceImpl sig=getById(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L78-L87 incomingBranch=None
```java
  78:     @Override
  79:     public XhyExpertApplyType getById(Integer shId, Long id) {
  80:         if (id == null) {
  81:             return null;
  82:         }
  83:         ZPExample example = new ZPExample(XhyExpertApplyType.class);
  84:         example.or().andEqualTo("shId", shId).andEqualTo("id", id).andEqualTo("deleted", 0);
  85:         List<XhyExpertApplyType> list = expertApplyTypeMapper.selectByExample(example);
  86:         return list == null || list.isEmpty() ? null : list.get(0);
  87:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.ActorTypeRefServiceImpl sig=listSubjectIdsByType(java.lang.Integer,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L113-L116 incomingBranch=L141 if (!DEFAULT_ACTOR_TYPE_ID.equals(exist.getActorTypeId()))
```java
 113:     @Override
 114:     public List<Long> listSubjectIdsByType(Integer shId, Integer subjectType, Long typeId) {
 115:         return actorTypeRefMapper.selectSubjectIdsByType(shId, subjectType, typeId);
 116:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.ExpertApplyTypeServiceImpl sig=validateDocTemplate(com.shy.db.entity.XhyExpertApplyType,java.lang.String) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L301-L325 incomingBranch=L158 if (StringUtils.isNotBlank(applyType.getDocTemplate()))
```java
 301:     /**
 302:      * 校验模板里的字段占位符：把该专家类型的完整字段集合（全局专家表单的申请页签 + 该类型的资料字段）
 303:      * 交给表单域检查，避免同一个占位符对应到多个字段、申请表的导出对不上号。
 304:      */
 305:     private void validateDocTemplate(XhyExpertApplyType applyType, String docTemplate) {
 306:         XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(applyType.getShId());
 307:         Long expertFormId = formConfig == null ? null : formConfig.getExpertForm();
 308:         if (expertFormId == null) {
 309:             // 还没配专家表单时无从校验，留到导出阶段
 310:             return;
 311:         }
 312:         List<FormPageBo> pages = new ArrayList<>(formService.getApplyPageFields(applyType.getShId(), expertFormId, true));
 313:         Long typeFormId = getTypeFormId(applyType.getShId(), applyType.getActorTypeId());
 314:         List<FormFieldBo> typeFields = expertApplyTypeSupport.loadTypeFields(applyType.getShId(), typeFormId);
 315:         if (!typeFields.isEmpty()) {
 316:             // 非默认类型：申请页的「个人信息」是人员类型表单那批字段，专家表单原来的个人信息字段不会再出现，
 317:             // 校验时把原页去掉，否则"占位符填成默认类型字段 id"的模板会被误放行
 318:             pages.removeIf(page -> Objects.equals(SubjectEnum.PERSON_FIELD_FORM.getSubjectType(), page.getFlag()));
 319:             pages.add(buildTypePage(applyType.getShId(), typeFormId, typeFields));
 320:         }
 321:         formService.validateDocTemplateAliases(pages, docTemplate);
 322:         // 再核一遍"模板里的占位符在不在这批字段里"：拿错类型（或默认类型）的字段 id 上传，
 323:         // 导出时那些位置只会空着，所以保存模板时就拦下来
 324:         formService.validateDocTemplatePlaceholders(pages, docTemplate);
 325:     }
```

### [8] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584 incomingBranch=L158 if (StringUtils.isNotBlank(applyType.getDocTemplate()))
```java
1580:     @Override
1581:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
1582:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
1583:         return formQueryService.getGlobalFormConfig(shId);
1584:     }
```

### [9] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getApplyPageFields(java.lang.Integer,java.lang.Long,boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2206-L2230 incomingBranch=L158 if (StringUtils.isNotBlank(applyType.getDocTemplate()))
```java
2206:     @Override
2207:     public List<FormPageBo> getApplyPageFields(Integer shId, Long formId, boolean showAllPage) {
2208:         List<XhyApplyField> applyFields = getApplyFields(formId);
2209:         Map<Long, XhyApplyField> applyFieldMap = applyFields.stream().collect(Collectors.toMap(XhyApplyField::getId, Function.identity()));
2210:         Map<Long, XhyFormField> fieldMap = getFieldByIds(new ArrayList<>(applyFieldMap.keySet()));
2211:         Map<Long, List<XhyFormField>> pageFieldMap = fieldMap.values().stream().peek(e -> BeanUtils.copyProperties(applyFieldMap.get(e.getId()), e))
2212:                 .collect(Collectors.groupingBy(XhyFormField::getPageId));
2213:         List<XhyFormPage> pageList = getPageList(shId, formId);
2214:         return pageList.stream().filter(e -> showAllPage || pageFieldMap.containsKey(e.getId()))
2215:                 .map(e -> {
2216:                     FormPageBo pageBo = new FormPageBo();
2217:                     BeanUtils.copyProperties(e, pageBo);
2218:                     List<FormFieldBo> fieldList = pageFieldMap.getOrDefault(e.getId(), new ArrayList<>())
2219:                             .stream().map(f -> {
2220:                                 FormFieldBo formFieldBo = f.trans2Bo();
2221:                                 formFieldBo.setEditable(true);
2222:                                 return formFieldBo;
2223:                             }).sorted(Comparator.comparing(FormFieldBo::getSortOrder)).collect(Collectors.toList());
2224:                     PageFieldBo pageFieldBo = new PageFieldBo();
2225:                     pageFieldBo.setIdx(1);
2226:                     pageFieldBo.setFields(fieldList);
2227:                     pageBo.setPageFieldAnswers(Collections.singletonList(pageFieldBo));
2228:                     return pageBo;
2229:                 }).collect(Collectors.toList());
2230:     }
```

### [10] role=service depth=4 class=com.shy.db.service.impl.ExpertApplyTypeServiceImpl sig=getTypeFormId(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L185-L197 incomingBranch=L158 if (StringUtils.isNotBlank(applyType.getDocTemplate()))
```java
 185:     @Override
 186:     public Long getTypeFormId(Integer shId, Long actorTypeId) {
 187:         if (actorTypeId == null || DEFAULT_ACTOR_TYPE_ID.equals(actorTypeId)) {
 188:             // 默认专家类型：没有额外资料，页面原样用全局专家表单
 189:             return null;
 190:         }
 191:         XhyActorType actorType = actorTypeService.getById(actorTypeId);
 192:         if (actorType == null || !Objects.equals(shId, actorType.getShId())) {
 193:             log.warn("专家类型关联的人员类型不存在或不属于该协会，按默认类型处理。shId={}, actorTypeId={}", shId, actorTypeId);
 194:             return null;
 195:         }
 196:         return actorType.getFormId();
 197:     }
```

### [11] role=component depth=4 class=com.shy.db.service.support.ExpertApplyTypeSupport sig=loadTypeFields(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/support/ExpertApplyTypeSupport.java#L116-L131 incomingBranch=L158 if (StringUtils.isNotBlank(applyType.getDocTemplate()))
```java
 116:     /**
 117:      * 取人员类型表单里可填的字段（{@code on_show = 1}）。
 118:      * 一个专家类型只对应一个人员类型，所以这批字段的显示与必填直接沿用该表单上的配置，不另配一份清单。
 119:      * <p>
 120:      * 除字段替换外，配置类型模板时也要用它算占位符，所以对外可见。
 121:      */
 122:     public List<FormFieldBo> loadTypeFields(Integer shId, Long typeFormId) {
 123:         if (typeFormId == null || typeFormId <= 0) {
 124:             return new ArrayList<>(0);
 125:         }
 126:         List<XhyFormField> fields = formService.getFields(shId, typeFormId, true);
 127:         if (fields == null || fields.isEmpty()) {
 128:             return new ArrayList<>(0);
 129:         }
 130:         return fields.stream().map(XhyFormField::trans2Bo).collect(Collectors.toList());
 131:     }
```

### [12] role=service depth=4 class=com.shy.db.service.impl.ExpertApplyTypeServiceImpl sig=buildTypePage(java.lang.Integer,java.lang.Long,java.util.List) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L327-L339 incomingBranch=L315 if (!typeFields.isEmpty())
```java
 327:     private FormPageBo buildTypePage(Integer shId, Long typeFormId, List<FormFieldBo> typeFields) {
 328:         PageFieldBo pageField = new PageFieldBo();
 329:         pageField.setShId(shId);
 330:         pageField.setFormId(typeFormId);
 331:         pageField.setIdx(1);
 332:         pageField.setFields(typeFields);
 333:         FormPageBo page = new FormPageBo();
 334:         page.setShId(shId);
 335:         page.setFormId(typeFormId);
 336:         page.setFlag(SubjectEnum.PERSON_FIELD_FORM.getSubjectType());
 337:         page.setPageFieldAnswers(Collections.singletonList(pageField));
 338:         return page;
 339:     }
```

### [13] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=validateDocTemplateAliases(java.util.List,java.lang.String) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1806-L1810 incomingBranch=L158 if (StringUtils.isNotBlank(applyType.getDocTemplate()))
```java
1806:     @Override
1807:     public void validateDocTemplateAliases(List<FormPageBo> pages, String mainTemplate) {
1808:         // 复用导出前的同一套校验：模板里同一别名落到多个字段时，导出会对不上号
1809:         validateTemplateAliases(pages == null ? Collections.emptyList() : pages, mainTemplate);
1810:     }
```

### [14] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=validateDocTemplatePlaceholders(java.util.List,java.lang.String) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1812-L1833 incomingBranch=L158 if (StringUtils.isNotBlank(applyType.getDocTemplate()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [15] role=service depth=5 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39 incomingBranch=L158 if (StringUtils.isNotBlank(applyType.getDocTemplate()))
```java
  35:     @Override
  36:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
  37:         // 与 FormServiceImpl#getGlobalFormConfig 逐字一致
  38:         return formConfigMapper.selectByPrimaryKey(shId);
  39:     }
```

### [16] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=getApplyFields(java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2232-L2237 incomingBranch=L158 if (StringUtils.isNotBlank(applyType.getDocTemplate()))
```java
2232:     @Override
2233:     public List<XhyApplyField> getApplyFields(Long formId) {
2234:         ZPExample example = new ZPExample(XhyApplyField.class);
2235:         example.and().andEqualTo("formId", formId).andEqualTo("deleted", 0);
2236:         return applyFieldMapper.selectByExample(example);
2237:     }
```

### [17] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=getFieldByIds(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1480-L1488 incomingBranch=L158 if (StringUtils.isNotBlank(applyType.getDocTemplate()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=getPageList(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L989-L996 incomingBranch=L158 if (StringUtils.isNotBlank(applyType.getDocTemplate()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=service depth=5 class=com.shy.db.service.impl.ActorTypeServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeServiceImpl.java#L72-L80 incomingBranch=L158 if (StringUtils.isNotBlank(applyType.getDocTemplate()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230 incomingBranch=L158 if (StringUtils.isNotBlank(applyType.getDocTemplate()))
```java
 226:     @Override
 227:     public List<XhyFormField> getFields(Integer shId, Long formId, Boolean onlyShow) {
 228:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
 229:         return formQueryService.getFields(shId, formId, onlyShow);
 230:     }
```

### [21] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=validateTemplateAliases(java.util.List,java.lang.String) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1907-L1925 incomingBranch=L158 if (StringUtils.isNotBlank(applyType.getDocTemplate()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=collectDocTemplateKnownIds(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1835-L1905 incomingBranch=L158 if (StringUtils.isNotBlank(applyType.getDocTemplate()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=component depth=5 class=com.shy.common.util.COSClientUtils sig=getFileBytesFromUrl(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L557-L559 incomingBranch=L158 if (StringUtils.isNotBlank(applyType.getDocTemplate()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=other depth=5 class=com.shy.common.util.FormTemplateCopyUtils sig=collectTemplatePlaceholderIds(byte[]) file=xhy-common/src/main/java/com/shy/common/util/FormTemplateCopyUtils.java#L134-L156 incomingBranch=L158 if (StringUtils.isNotBlank(applyType.getDocTemplate()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
