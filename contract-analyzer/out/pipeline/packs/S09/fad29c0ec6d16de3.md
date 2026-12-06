# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::fad29c0ec6d16de3`
- routeId: `fad29c0ec6d16de3`
- service: `xhy-api`
- complexity: `BRANCHED`
- methods: POST
- declaredPath: `/admin/process/form/bindProcessTemplate`
- resolvedPath: `/admin/process/form/bindProcessTemplate`
- controller: `AdminOaController`
- handlerSignature: `com.shy.admin.controller.AdminOaController#bindProcessTemplate(java.lang.Long,java.lang.Integer,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminOaController.java`
- handlerSummary: 绑定流程模板
- handlerDoc: 绑定流程模板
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
| id | queryOrForm | java.lang.Long | True |  |  |
| templateId | queryOrForm | java.lang.Integer | True |  |  |
| shId | context | java.lang.Integer | False |  | tenant.shId |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（3 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L164`、`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L98`、`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L755`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L164`、`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L98`、`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L755`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_oa_template, xhy_process_template
- tablesWritten: xhy_oa_template

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_oa_template | operation=templateMapper.selectByPrimaryKeyWithTenant(id,shId) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L97 | via=dao-method-heuristic
- #2 | kind=read | sqlOp=SELECT | table=xhy_process_template | operation=processTemplateMapper.selectByPrimaryKey(templateId) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L752 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #3 | kind=read | sqlOp=SELECT | table=xhy_process_template | operation=processTemplateMapper.selectByPrimaryKeyWithTenant(templateId,shId) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L753 | via=dao-method-heuristic
- #4 | kind=write | sqlOp=DML | table=xhy_oa_template | operation=templateMapper.updateByPrimaryKeySelective(oaTemplate) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L157 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(processTemplateService.getById(templateId,shId) == null,"流程模板不存在！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L164
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(template == null || Boolean.TRUE.equals(template.getDeleted()),"表单不存在！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L98
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L754 if (shId != null && template == null) | snippet=new ValidateException("流程模板不存在！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L755

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_oa_template ← operation=templateMapper.updateByPrimaryKeySelective(oaTemplate) callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L157

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 0 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminOaController sig=bindProcessTemplate(java.lang.Long,java.lang.Integer,java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminOaController.java#L98-L106 incomingBranch=None
```java
  98:     /**
  99:      * 绑定流程模板
 100:      */
 101:     @PostMapping("/bindProcessTemplate")
 102:     @Operation(summary = "绑定流程模板")
 103:     public Object bindProcessTemplate(@RequestParam Long id, @RequestParam Integer templateId, @RequestShId Integer shId) {
 104:         oaApplyService.bindProcessTemplate(id, templateId, shId);
 105:         return ResponseUtil.ok();
 106:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.OaApplyServiceImpl sig=bindProcessTemplate(java.lang.Long,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L160-L166 incomingBranch=None
```java
 160:     @Override
 161:     public void bindProcessTemplate(Long id, Integer templateId, Integer shId) {
 162:         // 表单与流程模板都必须属于当前租户，避免绑定其他协会的流程
 163:         requireTemplate(id, shId);
 164:         AssertUtils.error(processTemplateService.getById(templateId, shId) == null, "流程模板不存在！");
 165:         bindProcessTemplate(id, templateId);
 166:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.OaApplyServiceImpl sig=requireTemplate(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L93-L100 incomingBranch=None
```java
  93:     /**
  94:      * 校验表单属于当前租户且未删除
  95:      */
  96:     private XhyOaTemplate requireTemplate(Long id, Integer shId) {
  97:         XhyOaTemplate template = templateMapper.selectByPrimaryKeyWithTenant(id, shId);
  98:         AssertUtils.error(template == null || Boolean.TRUE.equals(template.getDeleted()), "表单不存在！");
  99:         return template;
 100:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.ProcessTemplateServiceImpl sig=getById(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L748-L758 incomingBranch=None
```java
 748:     @Override
 749:     public XhyProcessTemplate getById(Integer templateId, Integer shId) {
 750:         // 管理端按 id 查看模板时先校验租户归属，避免读取其他租户的流程配置
 751:         XhyProcessTemplate template = shId == null
 752:                 ? processTemplateMapper.selectByPrimaryKey(templateId)
 753:                 : processTemplateMapper.selectByPrimaryKeyWithTenant(templateId, shId);
 754:         if (shId != null && template == null) {
 755:             throw new ValidateException("流程模板不存在！");
 756:         }
 757:         return template;
 758:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.OaApplyServiceImpl sig=bindProcessTemplate(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L152-L158 incomingBranch=None
```java
 152:     @Override
 153:     public void bindProcessTemplate(Long id, Integer templateId) {
 154:         XhyOaTemplate oaTemplate = new XhyOaTemplate();
 155:         oaTemplate.setId(id);
 156:         oaTemplate.setProcessTemplateId(templateId);
 157:         templateMapper.updateByPrimaryKeySelective(oaTemplate);
 158:     }
```
