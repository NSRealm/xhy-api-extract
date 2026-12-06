# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::57f4eabfecddf8c7`
- routeId: `57f4eabfecddf8c7`
- service: `xhy-api`
- complexity: `SIMPLE_CRUD`
- methods: GET
- declaredPath: `/mms/homeIcon/list`
- resolvedPath: `/mms/homeIcon/list`
- controller: `MmsChamberController`
- handlerSignature: `com.shy.mms.controller.MmsChamberController#homeIconList(java.lang.Integer,java.lang.Integer,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/mms/controller/MmsChamberController.java`
- handlerSummary: 
- handlerDoc: 工具栏列表（由 /admin/homeIcon/list 迁移：mms 端统一走 /mms 前缀，参数与 admin 接口一致）
- authLevel: `bearer_token_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | query | java.lang.Integer | True |  |  |
| location | query | java.lang.Integer | False | 1 |  |
| subjectId | query | java.lang.Long | False |  |  |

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
- tablesRead: xhy_home_icon
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_home_icon | operation=homeIconMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L65 | via=SelectByExampleMapper.selectByExample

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
- 0, 443, 445

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.mms.controller.MmsChamberController sig=homeIconList(java.lang.Integer,java.lang.Integer,java.lang.Long) file=xhy-api/src/main/java/com/shy/mms/controller/MmsChamberController.java#L65-L72 incomingBranch=None
```java
  65:     /**
  66:      * 工具栏列表（由 /admin/homeIcon/list 迁移：mms 端统一走 /mms 前缀，参数与 admin 接口一致）
  67:      */
  68:     @GetMapping("homeIcon/list")
  69:     public Object homeIconList(@RequestParam Integer shId, @RequestParam(defaultValue = "1") Integer location,
  70:                                @RequestParam(required = false) Long subjectId) {
  71:         return ResponseUtil.ok(homeIconService.getList(shId, location, subjectId));
  72:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.HomeIconServiceImpl sig=getList(java.lang.Integer,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L48-L66 incomingBranch=None
```java
  48:     @Override
  49:     public List<XhyHomeIcon> getList(Integer shId, Integer location, Long subjectId) {
  50:         ZPExample example = new ZPExample(XhyHomeIcon.class);
  51:         Example.Criteria criteria = example.or().andEqualTo("shId", shId)
  52:                 .andEqualTo("deleted", 0);
  53:         if (location != null) {
  54:             criteria.andEqualTo("location", location);
  55:         } else {
  56:             // location 为空是「非主体工具栏」的通用查询：活动工具栏(3) 与活动模板工具栏(8) 都不能返回，
  57:             // 否则模板工具栏会被当成首页/我的工具栏展示出来
  58:             criteria.andNotEqualTo("location", HomeIconLocationEnum.ACTIVITY_TOOLBAR.getType())
  59:                     .andNotEqualTo("location", HomeIconLocationEnum.ACTIVITY_TEMPLATE_TOOLBAR.getType());
  60:         }
  61:         if (subjectId != null) {
  62:             criteria.andEqualTo("subjectId", subjectId);
  63:         }
  64:         example.setOrderByClause("sort_order");
  65:         return homeIconMapper.selectByExample(example);
  66:     }
```
