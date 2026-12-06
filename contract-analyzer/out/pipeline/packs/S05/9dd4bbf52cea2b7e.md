# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::9dd4bbf52cea2b7e`
- routeId: `9dd4bbf52cea2b7e`
- service: `xhy-api`
- complexity: `SIMPLE_CRUD`
- methods: GET
- declaredPath: `/${minaCp.name}/wx/expertApply/applyTypes`
- resolvedPath: `/mina/wx/expertApply/applyTypes`
- controller: `WxExpertApplyController`
- handlerSignature: `com.shy.wx.controller.WxExpertApplyController#applyTypes(java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxExpertApplyController.java`
- handlerSummary: 申请可选的专家类型
- authLevel: `mina_bearer_or_legacy`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.mina-anonymous] 会员端 /mina/** 匿名准入；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | query | java.lang.Integer | True |  |  |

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
- tablesRead: xhy_expert_apply_type
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_expert_apply_type | operation=expertApplyTypeMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L359 | via=SelectByExampleMapper.selectByExample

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

### [1] role=controller depth=0 class=com.shy.wx.controller.WxExpertApplyController sig=applyTypes(java.lang.Integer) file=xhy-api/src/main/java/com/shy/wx/controller/WxExpertApplyController.java#L75-L79 incomingBranch=None
```java
  75:     @GetMapping("/applyTypes")
  76:     @Operation(summary = "申请可选的专家类型")
  77:     public Object applyTypes(@RequestParam Integer shId) {
  78:         return ResponseUtil.ok(expertApplyTypeService.getEnabledList(shId));
  79:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ExpertApplyTypeServiceImpl sig=getEnabledList(java.lang.Integer) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L73-L76 incomingBranch=None
```java
  73:     @Override
  74:     public List<XhyExpertApplyType> getEnabledList(Integer shId) {
  75:         return selectList(shId, Boolean.TRUE);
  76:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ExpertApplyTypeServiceImpl sig=selectList(java.lang.Integer,java.lang.Boolean) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L351-L361 incomingBranch=None
```java
 351:     private List<XhyExpertApplyType> selectList(Integer shId, Boolean enable) {
 352:         ZPExample example = new ZPExample(XhyExpertApplyType.class);
 353:         Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
 354:         if (enable != null) {
 355:             criteria.andEqualTo("enable", enable);
 356:         }
 357:         // 默认类型恒排最前，其余按排序号
 358:         example.setOrderByClause("sort_order asc, id asc");
 359:         List<XhyExpertApplyType> list = expertApplyTypeMapper.selectByExample(example);
 360:         return list == null ? new ArrayList<>(0) : list;
 361:     }
```
