# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::c16faec34cb9d4ef`
- routeId: `c16faec34cb9d4ef`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/committeeActivityTopic/publish`
- resolvedPath: `/admin/committeeActivityTopic/publish`
- controller: `AdminCommitteeActivityTopicController`
- handlerSignature: `com.shy.admin.controller.AdminCommitteeActivityTopicController#publish(java.lang.Long,java.lang.Integer,com.shy.common.auth.entity.XhyPrincipal)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminCommitteeActivityTopicController.java`
- handlerSummary: 
- handlerDoc: 上下线（仅总会）：publishStatus 1 上线 / 0 下线；上线前校验阶段配置与申请表单字段已配好。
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
| topicId | queryOrForm | java.lang.Long | True |  |  |
| publishStatus | queryOrForm | java.lang.Integer | True |  |  |
| principal | context | com.shy.common.auth.entity.XhyPrincipal | False |  | auth.loginInfo |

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
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-committee/src/main/java/com/shy/db/service/impl/CommitteeActivityTopicServiceImpl.java#L188`、`xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L52`、`xhy-biz/xhy-biz-committee/src/main/java/com/shy/db/service/impl/CommitteeActivityTopicServiceImpl.java#L254`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-committee/src/main/java/com/shy/db/service/impl/CommitteeActivityTopicServiceImpl.java#L188`、`xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L52`、`xhy-biz/xhy-biz-committee/src/main/java/com/shy/db/service/impl/CommitteeActivityTopicServiceImpl.java#L254`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_committee_activity_topic, xhy_form_field, xhy_stage, xhy_stage_task
- tablesWritten: xhy_committee_activity_topic

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=DML | table=xhy_committee_activity_topic | operation=topicMapper.updateByPrimaryKeySelective(update) | callSite=xhy-biz/xhy-biz-committee/src/main/java/com/shy/db/service/impl/CommitteeActivityTopicServiceImpl.java#L205 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #2 | kind=read | sqlOp=SELECT | table=xhy_committee_activity_topic | operation=topicMapper.selectByPrimaryKey(topicId) | callSite=xhy-biz/xhy-biz-committee/src/main/java/com/shy/db/service/impl/CommitteeActivityTopicServiceImpl.java#L256 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #3 | kind=read | sqlOp=SELECT | table=xhy_stage | operation=stageMapper.selectByExample(example) | branch=L193 if (STATUS_ONLINE.equals(publishStatus)) | callSite=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StageQuerySupport.java#L90 | via=SelectByExampleMapper.selectByExample
- #4 | kind=read | sqlOp=SELECT | table=xhy_stage_task | operation=stageTaskMapper.selectByExample(example) | branch=L193 if (STATUS_ONLINE.equals(publishStatus)) | callSite=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StageQuerySupport.java#L116 | via=SelectByExampleMapper.selectByExample
- #5 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L193 if (STATUS_ONLINE.equals(publishStatus)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2936 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(publishStatus == null || (!STATUS_ONLINE.equals(publishStatus) && !STATUS_OFFLINE.equals(publishStatus)),"上下线状态不合法") | ev=xhy-biz/xhy-biz-committee/src/main/java/com/shy/db/service/impl/CommitteeActivityTopicServiceImpl.java#L188
- #2 | type=com.shy.common.exception.NoAuthorityException | via=throw | code=426 | status=200 | branch=L51 if (principal == null || principal.getShId() == null) | snippet=new NoAuthorityException() | ev=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L52
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.notNull | code=447 | status=200 | snippet=AssertUtils.notNull(topicId,"topicId") | ev=xhy-biz/xhy-biz-committee/src/main/java/com/shy/db/service/impl/CommitteeActivityTopicServiceImpl.java#L254
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(topic == null || Boolean.TRUE.equals(topic.getDeleted()),"主题不存在或已被删除") | ev=xhy-biz/xhy-biz-committee/src/main/java/com/shy/db/service/impl/CommitteeActivityTopicServiceImpl.java#L257
- #5 | type=com.shy.common.exception.NoAuthorityException | via=throw | code=426 | status=200 | branch=L88 if (!isHq(principal)) | snippet=new NoAuthorityException() | ev=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L92
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L193 if (STATUS_ONLINE.equals(publishStatus)) | snippet=AssertUtils.error(!template.isInitialized(),"请先完成阶段任务与申请表单配置") | ev=xhy-biz/xhy-biz-committee/src/main/java/com/shy/db/service/impl/CommitteeActivityTopicServiceImpl.java#L299
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L193 if (STATUS_ONLINE.equals(publishStatus)) | snippet=AssertUtils.error(applyTask == null,"请先完成阶段任务与申请表单配置") | ev=xhy-biz/xhy-biz-committee/src/main/java/com/shy/db/service/impl/CommitteeActivityTopicServiceImpl.java#L301
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L193 if (STATUS_ONLINE.equals(publishStatus)) | snippet=AssertUtils.error(!Boolean.TRUE.equals(applyTask.getFieldConfigured()),"请先为申请表单配置字段") | ev=xhy-biz/xhy-biz-committee/src/main/java/com/shy/db/service/impl/CommitteeActivityTopicServiceImpl.java#L302
- #9 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L37 if (request == null) | snippet=new BizException("系统异常，未获取到请求") | ev=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L38
- #10 | type=com.shy.common.exception.AuthorityExpiredException | via=throw | status=200 | branch=L44 if (authentication == null) | snippet=new AuthorityExpiredException() | ev=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L45
- #11 | type=com.shy.common.exception.NoAuthorityException | via=throw | code=426 | status=200 | branch=L100 if (loginShId == null || !Objects.equals(loginShId,dataShId)) | snippet=new NoAuthorityException() | ev=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L102
- #12 | type=com.shy.common.exception.NoAuthorityException | via=throw | code=426 | status=200 | branch=L61 if (principal == null || principal.getShId() == null) | snippet=new NoAuthorityException() | ev=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L62
- #13 | type=com.shy.common.exception.AuthorityExpiredException | via=throw | status=200 | branch=L134 if (mustExist && StringUtils.isBlank(token)) | snippet=new AuthorityExpiredException() | ev=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L135
- #14 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.notNull | code=447 | status=200 | branch=L193 if (STATUS_ONLINE.equals(publishStatus)) | snippet=AssertUtils.notNull(shId,"shId") | ev=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageTemplateServiceImpl.java#L331
- #15 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L193 if (STATUS_ONLINE.equals(publishStatus)) | snippet=AssertUtils.error(StageBizTypeEnum.getByKey(bizType) == null,"业务类型不合法") | ev=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageTemplateServiceImpl.java#L333

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.CommitteeActivityTopicServiceImpl | method=publish(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Long) | evidence=xhy-biz/xhy-biz-committee/src/main/java/com/shy/db/service/impl/CommitteeActivityTopicServiceImpl.java#L183

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_committee_activity_topic ← operation=topicMapper.updateByPrimaryKeySelective(update) callSite=xhy-biz/xhy-biz-committee/src/main/java/com/shy/db/service/impl/CommitteeActivityTopicServiceImpl.java#L205

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 3 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminCommitteeActivityTopicController sig=publish(java.lang.Long,java.lang.Integer,com.shy.common.auth.entity.XhyPrincipal) file=xhy-api/src/main/java/com/shy/admin/controller/AdminCommitteeActivityTopicController.java#L59-L67 incomingBranch=None
```java
  59:     /**
  60:      * 上下线（仅总会）：publishStatus 1 上线 / 0 下线；上线前校验阶段配置与申请表单字段已配好。
  61:      */
  62:     @PostMapping("/publish")
  63:     public Object publish(@RequestParam Long topicId, @RequestParam Integer publishStatus,
  64:                           @LoginInfo XhyPrincipal principal) {
  65:         topicService.publish(principal.getShId(), topicId, publishStatus, principal.getUserId());
  66:         return ResponseUtil.ok();
  67:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.CommitteeActivityTopicServiceImpl sig=publish(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-committee/src/main/java/com/shy/db/service/impl/CommitteeActivityTopicServiceImpl.java#L182-L207 incomingBranch=None
```java
 182:     @Override
 183:     @Transactional(rollbackFor = Exception.class)
 184:     public void publish(Integer shId, Long topicId, Integer publishStatus, Long userId) {
 185:         XhyPrincipal principal = permissionChecker.currentPrincipal();
 186:         XhyCommitteeActivityTopic topic = getTopic(shId, topicId, principal);
 187:         permissionChecker.assertHq(principal);
 188:         AssertUtils.error(publishStatus == null
 189:                         || (!STATUS_ONLINE.equals(publishStatus) && !STATUS_OFFLINE.equals(publishStatus)),
 190:                 "上下线状态不合法");
 191: 
 192:         Date now = new Date();
 193:         if (STATUS_ONLINE.equals(publishStatus)) {
 194:             assertConfigReady(shId, topic);
 195:         }
 196:         XhyCommitteeActivityTopic update = new XhyCommitteeActivityTopic();
 197:         update.setId(topic.getId());
 198:         update.setPublishStatus(publishStatus);
 199:         // 上线自动打点发布时间（重复上线刷新为最近一次上线时间）；下线保留上次发布时间
 200:         if (STATUS_ONLINE.equals(publishStatus)) {
 201:             update.setPublishTime(now);
 202:         }
 203:         update.setUpdateUserId(userId);
 204:         update.setUpdateTime(now);
 205:         topicMapper.updateByPrimaryKeySelective(update);
 206:         log.info("专委会活动主题上下线：shId={}, topicId={}, publishStatus={}", shId, topicId, publishStatus);
 207:     }
```

### [3] role=component depth=2 class=com.shy.db.service.StagePermissionChecker sig=currentPrincipal() file=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L46-L55 incomingBranch=None
```java
  46:     /**
  47:      * 取当前登录身份（管理端接口必有登录态，取不到直接抛登录/权限异常）。
  48:      */
  49:     public XhyPrincipal currentPrincipal() {
  50:         XhyPrincipal principal = tokenUtils.getPrincipal();
  51:         if (principal == null || principal.getShId() == null) {
  52:             throw new NoAuthorityException();
  53:         }
  54:         return principal;
  55:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.CommitteeActivityTopicServiceImpl sig=getTopic(java.lang.Integer,java.lang.Long,com.shy.common.auth.entity.XhyPrincipal) file=xhy-biz/xhy-biz-committee/src/main/java/com/shy/db/service/impl/CommitteeActivityTopicServiceImpl.java#L250-L260 incomingBranch=None
```java
 250:     /**
 251:      * 取主题并校验：存在、未删除、属于本租户（shId 与登录上下文一致）。
 252:      */
 253:     private XhyCommitteeActivityTopic getTopic(Integer shId, Long topicId, XhyPrincipal principal) {
 254:         AssertUtils.notNull(topicId, "topicId");
 255:         permissionChecker.assertSameShId(permissionChecker.currentShId(principal), shId);
 256:         XhyCommitteeActivityTopic topic = topicMapper.selectByPrimaryKey(topicId);
 257:         AssertUtils.error(topic == null || Boolean.TRUE.equals(topic.getDeleted()), "主题不存在或已被删除");
 258:         permissionChecker.assertSameShId(shId, topic.getShId());
 259:         return topic;
 260:     }
```

### [5] role=component depth=2 class=com.shy.db.service.StagePermissionChecker sig=assertHq(com.shy.common.auth.entity.XhyPrincipal) file=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L84-L94 incomingBranch=None
```java
  84:     /**
  85:      * 仅总会可执行的动作（初始化、配置、确认/退回、推进/特批/回退、完成）。
  86:      */
  87:     public void assertHq(XhyPrincipal principal) {
  88:         if (!isHq(principal)) {
  89:             log.warn("阶段任务引擎越权操作：仅总会可执行，shId={}, adminBranch={}",
  90:                     principal == null ? null : principal.getShId(),
  91:                     principal == null ? null : principal.getAdminBranch());
  92:             throw new NoAuthorityException();
  93:         }
  94:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.CommitteeActivityTopicServiceImpl sig=assertConfigReady(java.lang.Integer,com.shy.db.entity.XhyCommitteeActivityTopic) file=xhy-biz/xhy-biz-committee/src/main/java/com/shy/db/service/impl/CommitteeActivityTopicServiceImpl.java#L293-L304 incomingBranch=L193 if (STATUS_ONLINE.equals(publishStatus))
```java
 293:     /**
 294:      * 上线前置校验：阶段配置已初始化 + 第一个阶段的第一张任务（= 申请表单）已配置字段。
 295:      * 否则分支点「发起」才会报错，属于可提前拦截的体验问题。
 296:      */
 297:     private void assertConfigReady(Integer shId, XhyCommitteeActivityTopic topic) {
 298:         StageTemplateListVo template = stageTemplateService.getTemplateList(shId, BIZ_TYPE, topic.getId());
 299:         AssertUtils.error(!template.isInitialized(), "请先完成阶段任务与申请表单配置");
 300:         StageTaskVo applyTask = firstApplyTask(template);
 301:         AssertUtils.error(applyTask == null, "请先完成阶段任务与申请表单配置");
 302:         AssertUtils.error(!Boolean.TRUE.equals(applyTask.getFieldConfigured()),
 303:                 "请先为申请表单配置字段");
 304:     }
```

### [7] role=component depth=3 class=com.shy.common.util.TokenUtils sig=getPrincipal() file=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L35-L48 incomingBranch=None
```java
  35:     public XhyPrincipal getPrincipal() {
  36:         HttpServletRequest request = RequestContextUtil.getRequest();
  37:         if (request == null) {
  38:             throw new BizException("系统异常，未获取到请求");
  39:         }
  40: 
  41:         String tokenKey = getTokenKey(request, true);
  42:         //redis获取认证信息
  43:         Authentication authentication = redisTokenStore.readAuthentication(tokenKey);
  44:         if (authentication == null) {
  45:             throw new AuthorityExpiredException();
  46:         }
  47:         return ((XhyPrincipal) authentication.getPrincipal());
  48:     }
```

### [8] role=component depth=3 class=com.shy.db.service.StagePermissionChecker sig=assertSameShId(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L96-L104 incomingBranch=None
```java
  96:     /**
  97:      * 校验数据归属协会与登录协会一致（所有按 id 取到的实例/定义/记录都要过这一关，防跨租户越权）。
  98:      */
  99:     public void assertSameShId(Integer loginShId, Integer dataShId) {
 100:         if (loginShId == null || !Objects.equals(loginShId, dataShId)) {
 101:             log.warn("阶段任务引擎越权访问：数据 shId={} 与登录 shId={} 不一致", dataShId, loginShId);
 102:             throw new NoAuthorityException();
 103:         }
 104:     }
```

### [9] role=component depth=3 class=com.shy.db.service.StagePermissionChecker sig=currentShId(com.shy.common.auth.entity.XhyPrincipal) file=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L57-L65 incomingBranch=None
```java
  57:     /**
  58:      * 取当前登录身份所属协会 id（多租户口径的唯一来源，禁止用前端传入的 shId）。
  59:      */
  60:     public Integer currentShId(XhyPrincipal principal) {
  61:         if (principal == null || principal.getShId() == null) {
  62:             throw new NoAuthorityException();
  63:         }
  64:         return principal.getShId();
  65:     }
```

### [10] role=component depth=3 class=com.shy.db.service.StagePermissionChecker sig=isHq(com.shy.common.auth.entity.XhyPrincipal) file=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L77-L82 incomingBranch=None
```java
  77:     /**
  78:      * 是否总会身份。
  79:      */
  80:     public boolean isHq(XhyPrincipal principal) {
  81:         return principal != null && principal.getAdminBranch() == HQ_BRANCH_ID;
  82:     }
```

### [11] role=service depth=3 class=com.shy.db.service.impl.StageTemplateServiceImpl sig=getTemplateList(java.lang.Integer,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageTemplateServiceImpl.java#L65-L99 incomingBranch=L193 if (STATUS_ONLINE.equals(publishStatus))
```java
  65:     @Override
  66:     public StageTemplateListVo getTemplateList(Integer shId, Integer bizType, Long configOwnerId) {
  67:         XhyPrincipal principal = permissionChecker.currentPrincipal();
  68:         assertShIdAndBizType(shId, bizType, principal);
  69: 
  70:         // 只读接口：不校验总会身份 —— 分支机构发起活动时要读配置定位申请表单
  71:         StageTemplateListVo result = new StageTemplateListVo();
  72:         List<XhyStage> stages = stageQuery.getStagesByBizType(shId, bizType, configOwnerId);
  73:         if (stages.isEmpty()) {
  74:             // 未初始化：stages 空 + initialized=false，前端据此展示"一键生成默认阶段与任务"空态
  75:             return result;
  76:         }
  77:         // 一次取回全部阶段的任务，避免在阶段循环里查库
  78:         Map<Long, List<XhyStageTask>> taskMap = stageQuery.getTasksByStageIds(shId, stages.stream()
  79:                 .map(XhyStage::getId).collect(Collectors.toList()));
  80:         // 一次取回全部任务表单的已配字段，判断"字段未配置"弱提示，避免逐任务查库
  81:         Set<Long> configuredFormIds = findConfiguredFormIds(shId, taskMap);
  82: 
  83:         List<StageTemplateVo> stageVos = new ArrayList<>(stages.size());
  84:         for (int i = 0; i < stages.size(); i++) {
  85:             XhyStage stage = stages.get(i);
  86:             StageTemplateVo vo = new StageTemplateVo();
  87:             vo.setId(stage.getId());
  88:             vo.setStageName(stage.getStageName());
  89:             vo.setSort(stage.getSort());
  90:             // 第一个阶段（sort 最小）即申请表单所在阶段
  91:             vo.setApplyStage(i == 0);
  92:             vo.setTasks(toTaskVos(stage.getId(), taskMap.getOrDefault(stage.getId(), Collections.emptyList()),
  93:                     configuredFormIds, i == 0));
  94:             stageVos.add(vo);
  95:         }
  96:         result.setInitialized(true);
  97:         result.setStages(stageVos);
  98:         return result;
  99:     }
```

### [12] role=service depth=3 class=com.shy.db.service.impl.CommitteeActivityTopicServiceImpl sig=firstApplyTask(com.shy.db.vo.StageTemplateListVo) file=xhy-biz/xhy-biz-committee/src/main/java/com/shy/db/service/impl/CommitteeActivityTopicServiceImpl.java#L306-L318 incomingBranch=L193 if (STATUS_ONLINE.equals(publishStatus))
```java
 306:     /**
 307:      * 申请表单 = 第一个阶段的第一张任务；未初始化/该阶段无任务时返回 null。
 308:      */
 309:     private StageTaskVo firstApplyTask(StageTemplateListVo template) {
 310:         if (template == null || template.getStages() == null || template.getStages().isEmpty()) {
 311:             return null;
 312:         }
 313:         StageTemplateVo firstStage = template.getStages().get(0);
 314:         if (firstStage == null || firstStage.getTasks() == null || firstStage.getTasks().isEmpty()) {
 315:             return null;
 316:         }
 317:         return firstStage.getTasks().get(0);
 318:     }
```

### [13] role=other depth=4 class=com.shy.common.util.RequestContextUtil sig=getRequest() file=xhy-common/src/main/java/com/shy/common/util/RequestContextUtil.java#L21-L27 incomingBranch=None
```java
  21:     public static HttpServletRequest getRequest() {
  22:         ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
  23:         if (requestAttributes != null) {
  24:             return requestAttributes.getRequest();
  25:         }
  26:         return null;
  27:     }
```

### [14] role=component depth=4 class=com.shy.common.util.TokenUtils sig=getTokenKey(javax.servlet.http.HttpServletRequest,boolean) file=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L124-L138 incomingBranch=None
```java
 124:     /**
 125:      * 取 token（mustExist=true 时无 token 视为"凭证缺失"）：
 126:      * 抛 {@link AuthorityExpiredException} → errno 401「登录过期！」，由客户端静默重登 + 重放自愈。
 127:      * <p>
 128:      * 历史说明：早期设计曾计划在此抛 NeedWxLoginException（errno 448），但该分支最终收敛为 401
 129:      * （未携带 token 与 token 失效用同一个码，客户端动作一致：重登 + 重放），448 目前没有任何抛出点，
 130:      * 客户端也不应再对 448 做特殊处理。码表见 mina/utils/errno.js。
 131:      */
 132:     private String getTokenKey(HttpServletRequest request, boolean mustExist) {
 133:         String token = resolveBearerToken(request);
 134:         if (mustExist && StringUtils.isBlank(token)) {
 135:             throw new AuthorityExpiredException();
 136:         }
 137:         return token;
 138:     }
```

### [15] role=service depth=4 class=com.shy.db.service.impl.StageTemplateServiceImpl sig=assertShIdAndBizType(java.lang.Integer,java.lang.Integer,com.shy.common.auth.entity.XhyPrincipal) file=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageTemplateServiceImpl.java#L327-L334 incomingBranch=L193 if (STATUS_ONLINE.equals(publishStatus))
```java
 327:     /**
 328:      * 多租户与业务类型校验：shId 必须与登录上下文一致，bizType 必须是已知枚举。
 329:      */
 330:     private void assertShIdAndBizType(Integer shId, Integer bizType, XhyPrincipal principal) {
 331:         AssertUtils.notNull(shId, "shId");
 332:         permissionChecker.assertSameShId(permissionChecker.currentShId(principal), shId);
 333:         AssertUtils.error(StageBizTypeEnum.getByKey(bizType) == null, "业务类型不合法");
 334:     }
```

### [16] role=component depth=4 class=com.shy.db.service.StageQuerySupport sig=getStagesByBizType(java.lang.Integer,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StageQuerySupport.java#L76-L91 incomingBranch=L193 if (STATUS_ONLINE.equals(publishStatus))
```java
  76:     /**
  77:      * 查某租户某业务类型 + 指定配置归属的阶段定义，按 sort 升序（sort 决定阶段推进顺序）。
  78:      * 用途：配置页列表、初始化幂等判断、整单保存对账、建实例快照、同步比对配置侧、阶段计数。
  79:      * <p>
  80:      * configOwnerId 是**中性的配置归属**（0 = 未分归属的兼容值）：同一 bizType 下可以有多套配置，
  81:      * 不按它过滤会把别的主题的阶段混进来。传 null 按 0 处理（兼容未分归属的历史调用）。
  82:      */
  83:     public List<XhyStage> getStagesByBizType(Integer shId, Integer bizType, Long configOwnerId) {
  84:         // 单次使用的简单等值条件：直接内联（硬规则 #3）；sh_id / deleted=0 / 配置归属 一律带上
  85:         ZPExample example = new ZPExample(XhyStage.class);
  86:         example.and().andEqualTo("shId", shId).andEqualTo("bizType", bizType)
  87:                 .andEqualTo("configOwnerId", configOwnerId == null ? 0L : configOwnerId)
  88:                 .andEqualTo("deleted", false);
  89:         example.setOrderByClause(" sort asc, id asc ");
  90:         return stageMapper.selectByExample(example);
  91:     }
```

### [17] role=component depth=4 class=com.shy.db.service.StageQuerySupport sig=getTasksByStageIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StageQuerySupport.java#L104-L118 incomingBranch=L193 if (STATUS_ONLINE.equals(publishStatus))
```java
 104:     /**
 105:      * 按阶段id集合批量查任务定义，并在内存按 stage_id 分组（一次查回，避免在阶段循环里查库）。
 106:      * 用途：建实例快照、同步比对配置侧、配置页列表。stageIds 为空时返回空 Map（不发起查询）。
 107:      */
 108:     public Map<Long, List<XhyStageTask>> getTasksByStageIds(Integer shId, List<Long> stageIds) {
 109:         // 入参为空时不发起查询：andIn 空集合会拼出无效 SQL，且调用方本来就期望空结果
 110:         if (stageIds.isEmpty()) {
 111:             return Collections.emptyMap();
 112:         }
 113:         ZPExample example = new ZPExample(XhyStageTask.class);
 114:         example.and().andEqualTo("shId", shId).andEqualTo("deleted", false).andIn("stageId", stageIds);
 115:         example.setOrderByClause(" sort asc, id asc ");
 116:         return stageTaskMapper.selectByExample(example).stream()
 117:                 .collect(Collectors.groupingBy(XhyStageTask::getStageId));
 118:     }
```

### [18] role=service depth=4 class=com.shy.db.service.impl.StageTemplateServiceImpl sig=findConfiguredFormIds(java.lang.Integer,java.util.Map) file=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageTemplateServiceImpl.java#L372-L383 incomingBranch=L193 if (STATUS_ONLINE.equals(publishStatus))
```java
 372:     /**
 373:      * 取"已有启用字段"的表单 id 集合（一次批量查库），用于任务行的"字段未配置"弱提示。
 374:      */
 375:     private Set<Long> findConfiguredFormIds(Integer shId, Map<Long, List<XhyStageTask>> taskMap) {
 376:         Set<Long> formIds = taskMap.values().stream().flatMap(List::stream)
 377:                 .map(XhyStageTask::getFormId).filter(Objects::nonNull).collect(Collectors.toCollection(LinkedHashSet::new));
 378:         if (formIds.isEmpty()) {
 379:             return Collections.emptySet();
 380:         }
 381:         return formService.getFieldsByFormIds(shId, new ArrayList<>(formIds), true).stream()
 382:                 .map(e -> e.getFormId()).filter(Objects::nonNull).collect(Collectors.toSet());
 383:     }
```

### [19] role=service depth=4 class=com.shy.db.service.impl.StageTemplateServiceImpl sig=toTaskVos(java.lang.Long,java.util.List,java.util.Set,boolean) file=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageTemplateServiceImpl.java#L385-L408 incomingBranch=L193 if (STATUS_ONLINE.equals(publishStatus))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=component depth=5 class=com.shy.common.util.TokenUtils sig=resolveBearerToken(javax.servlet.http.HttpServletRequest) file=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L108-L122 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=getFieldsByFormIds(java.lang.Integer,java.util.List,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2921-L2937 incomingBranch=L193 if (STATUS_ONLINE.equals(publishStatus))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
