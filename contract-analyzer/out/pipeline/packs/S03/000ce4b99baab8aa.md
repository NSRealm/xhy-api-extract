# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::000ce4b99baab8aa`
- routeId: `000ce4b99baab8aa`
- service: `xhy-api`
- complexity: `SIMPLE_CRUD`
- methods: GET
- declaredPath: `/minaAdmin/form/listWithPage`
- resolvedPath: `/minaAdmin/form/listWithPage`
- controller: `MinaAdminFormController`
- handlerSignature: `com.shy.minaAdmin.controller.MinaAdminFormController#listWithPage(java.lang.Integer,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminFormController.java`
- handlerSummary: 表单分页
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [ratelimit.global-ip-uri] 全局 IP+URI 频控与官网关闭开关过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L45-L48`、`xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L33-L179`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L66`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L181`
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | query | java.lang.Integer | True |  |  |
| formId | query | java.lang.Long | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_form_field
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
（无业务异常）

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49
- ev#2 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#3 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#4 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144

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
- 0, 443, 445

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.minaAdmin.controller.MinaAdminFormController sig=listWithPage(java.lang.Integer,java.lang.Long) file=xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminFormController.java#L39-L45 incomingBranch=None
```java
  39:     @Operation(summary="表单分页")
  40:     @GetMapping("/listWithPage")
  41:     public Object listWithPage(@RequestParam Integer shId, @RequestParam Long formId) {
  42:         List<XhyFormField> questions = formService.getFields(shId, formId, false);
  43:         Map<Long, List<XhyFormField>> map = questions.stream().collect(Collectors.groupingBy(XhyFormField::getPageId));
  44:         return ResponseUtil.ok(map);
  45:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.FormServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230 incomingBranch=None
```java
 226:     @Override
 227:     public List<XhyFormField> getFields(Integer shId, Long formId, Boolean onlyShow) {
 228:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
 229:         return formQueryService.getFields(shId, formId, onlyShow);
 230:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L75-L79 incomingBranch=None
```java
  75:     @Override
  76:     public List<XhyFormField> getFields(Integer shId, Long formId, Boolean onlyShow) {
  77:         // 与 FormServiceImpl#getFields(3 参) 一致：转发到 4 参重载
  78:         return getFields(shId, formId, onlyShow, null);
  79:     }
```

### [4] role=service depth=3 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L81-L98 incomingBranch=None
```java
  81:     @Override
  82:     public List<XhyFormField> getFields(Integer shId, Long formId, Boolean onlyShow, Boolean hiddenSign) {
  83:         // 与 FormServiceImpl#getFields(4 参) 逐字一致
  84:         ZPExample example = new ZPExample(XhyFormField.class);
  85:         Example.Criteria criteria = example.or().andEqualTo("formId", formId).andEqualTo("shId", shId)
  86:                 .andEqualTo("deleted", 0);
  87:         if (onlyShow) {
  88:             criteria.andEqualTo("onShow", 1);
  89:         }
  90:         if(hiddenSign != null && hiddenSign){
  91:             criteria.andNotEqualTo("paramType", FormFieldTypeEnum.HAND_SIGN.getCode());
  92:         }
  93:         example.setOrderByClause("page_id,sort_order");
  94:         List<XhyFormField> formFields = fieldMapper.selectByExample(example);
  95:         formFieldReadSupport.fillOptionCounter(formFields);
  96: 
  97:         return formFields;
  98:     }
```

### [5] role=component depth=4 class=com.shy.db.service.support.FormFieldReadSupport sig=fillOptionCounter(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L41-L56 incomingBranch=None
```java
  41:     /**
  42:      * 回填选项计数（存 redis）；与原 FormServiceImpl#fillOptionCounter 逐字一致（异常静默吞掉）
  43:      */
  44:     public void fillOptionCounter(List<XhyFormField> formFields) {
  45:         try {
  46:             formFields.forEach(e -> {
  47:                 if (e.getCounterEnable() && e.getOption() != null) {
  48:                     e.getOption().forEach(a -> {
  49:                         Object count = redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":" + a.getId());
  50:                         a.setC(count != null ? Integer.parseInt(count.toString()) : null);
  51:                     });
  52:                 }
  53:             });
  54:         }catch (Exception ignored){
  55:         }
  56:     }
```

### [6] role=other depth=5 class=com.shy.common.util.RedisUtil sig=get(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146 incomingBranch=L47 if (e.getCounterEnable() && e.getOption() != null)
```java
 134:     /**
 135:      * 普通缓存获取
 136:      *
 137:      * @param key 键
 138:      * @return 值
 139:      */
 140:     public Object get(String key) {
 141:         try {
 142:             return key == null ? null : redisTemplate.opsForValue().get(key);
 143:         } finally {
 144:             RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory());
 145:         }
 146:     }
```
