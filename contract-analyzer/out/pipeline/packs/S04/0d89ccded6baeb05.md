# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::0d89ccded6baeb05`
- routeId: `0d89ccded6baeb05`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/mms/practitioner/equipment/remove`
- resolvedPath: `/mms/practitioner/equipment/remove`
- controller: `MmsPractitionerController`
- handlerSignature: `com.shy.mms.controller.MmsPractitionerController#removeEquipment(java.lang.Integer,java.util.List)`
- handlerFile: `xhy-api/src/main/java/com/shy/mms/controller/MmsPractitionerController.java`
- handlerSummary: 删除从业机构仪器设备
- authLevel: `bearer_token_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | queryOrForm | java.lang.Integer | True |  |  |
| ids | queryOrForm | java.util.List<java.lang.Long> | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（2 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerEquipmentServiceImpl.java#L106`、`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerEquipmentServiceImpl.java#L111`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_practitioner_equipment
- tablesWritten: xhy_practitioner_equipment

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_practitioner_equipment | operation=equipmentMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerEquipmentServiceImpl.java#L110 | via=SelectByExampleMapper.selectByExample
- #2 | kind=write | sqlOp=DML | table=xhy_practitioner_equipment | operation=equipmentMapper.batchUpdateSelective(updateList) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerEquipmentServiceImpl.java#L121 | via=dao-method-heuristic

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(shId == null || ids == null || ids.isEmpty(),"参数不能为空") | ev=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerEquipmentServiceImpl.java#L106
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(equipmentList == null || equipmentList.isEmpty(),"仪器设备不存在") | ev=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerEquipmentServiceImpl.java#L111

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.PractitionerEquipmentServiceImpl | method=remove(java.lang.Integer,java.util.List) | evidence=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerEquipmentServiceImpl.java#L104

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_practitioner_equipment ← operation=equipmentMapper.batchUpdateSelective(updateList) callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerEquipmentServiceImpl.java#L121

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 0 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.mms.controller.MmsPractitionerController sig=removeEquipment(java.lang.Integer,java.util.List) file=xhy-api/src/main/java/com/shy/mms/controller/MmsPractitionerController.java#L229-L234 incomingBranch=None
```java
 229:     @PostMapping("equipment/remove")
 230:     @Operation(summary = "删除从业机构仪器设备")
 231:     public Object removeEquipment(@RequestParam Integer shId, @RequestParam List<Long> ids) {
 232:         practitionerEquipmentService.remove(shId, ids);
 233:         return ResponseUtil.ok();
 234:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.PractitionerEquipmentServiceImpl sig=remove(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerEquipmentServiceImpl.java#L103-L122 incomingBranch=None
```java
 103:     @Override
 104:     @Transactional(rollbackFor = Exception.class)
 105:     public void remove(Integer shId, List<Long> ids) {
 106:         AssertUtils.error(shId == null || ids == null || ids.isEmpty(), "参数不能为空");
 107: 
 108:         ZPExample example = new ZPExample(XhyPractitionerEquipment.class);
 109:         example.or().andEqualTo("shId", shId).andIn("id", ids).andEqualTo("deleted", false);
 110:         List<XhyPractitionerEquipment> equipmentList = equipmentMapper.selectByExample(example);
 111:         AssertUtils.error(equipmentList == null || equipmentList.isEmpty(), "仪器设备不存在");
 112: 
 113:         Date now = new Date();
 114:         List<XhyPractitionerEquipment> updateList = equipmentList.stream().map(item -> {
 115:             XhyPractitionerEquipment update = new XhyPractitionerEquipment();
 116:             update.setId(item.getId());
 117:             update.setDeleted(true);
 118:             update.setUpdateTime(now);
 119:             return update;
 120:         }).collect(Collectors.toList());
 121:         equipmentMapper.batchUpdateSelective(updateList);
 122:     }
```
