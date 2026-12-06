# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::defb90e04b3fb4d4`
- routeId: `defb90e04b3fb4d4`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/pcWeb/home/periodicals`
- resolvedPath: `/pcWeb/home/periodicals`
- controller: `PcHomeController`
- handlerSignature: `com.shy.pcWeb.controller.PcHomeController#periodical(java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/pcWeb/controller/PcHomeController.java`
- handlerSummary: 
- authLevel: `public_ignore_path`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
- keyCrosscutting:
  - [auth.ignore-path] 安全链白名单（完全跳过认证与主体校验）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
  - [ratelimit.global-ip-uri] 全局 IP+URI 频控与官网关闭开关过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L45-L48`、`xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L33-L179`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L66`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L181`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.domain-mapping-api] 官网域名映射租户/站点注入（xhy-api @DomainMapping）；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/DomainMappingResolverRegistrar.java#L65-L67`、`xhy-api/src/main/java/com/shy/pcWeb/config/DomainMappingResolverRegistrar.java#L34-L70`、`xhy-api/src/main/java/com/shy/pcWeb/config/ShIdDomainMappingResolver.java#L29-L145`、`xhy-api/src/main/java/com/shy/pcWeb/config/anno/DomainMapping.java#L14-L17`
  - [param.request-user] @RequestUser 当前登录用户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L20`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestUserResolver.java#L31-L70`、`xhy-common/src/main/java/com/shy/common/annotation/RequestUser.java#L14-L23`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shIdMapping | context | java.lang.Integer | False |  | pcWeb.domainShId |
| tagId | query | java.lang.Integer | False |  |  |
| userId | context | java.lang.Long | False |  | auth.user |
| page | query | java.lang.Integer | False | 1 |  |
| size | query | java.lang.Integer | False | 10 |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 3 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（1 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/PeriodicalServiceImpl.java#L85`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/PeriodicalServiceImpl.java#L85`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_classification, zp_periodical, zp_role
- tablesWritten: zp_role

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_periodical | operation=periodicalMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/PeriodicalServiceImpl.java#L88 | via=SelectByExampleMapper.selectByExample
- #2 | kind=write | sqlOp=DML | table=zp_role | operation=roleMapper.batchInsertSelective(list) | branch=L36 if (roleList == null || roleList.isEmpty()) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L43 | via=dao-method-heuristic
- #3 | kind=read | sqlOp=SELECT | table=xhy_classification | operation=classificationMapper.selectByExample(example) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L59 | via=SelectByExampleMapper.selectByExample
- #4 | kind=read | sqlOp=SELECT | table=zp_role | operation=roleMapper.selectByExample(example) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L213 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L84 if (tagId != null && !tagIdList.contains(tagId)) | snippet=new ValidateException("该分类不存在") | ev=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/PeriodicalServiceImpl.java#L85

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 zp_role ← operation=roleMapper.batchInsertSelective(list) callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L43；branch=L36 if (roleList == null || roleList.isEmpty())

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 1 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.pcWeb.controller.PcHomeController sig=periodical(java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer) file=xhy-api/src/main/java/com/shy/pcWeb/controller/PcHomeController.java#L151-L156 incomingBranch=None
```java
 151:     @GetMapping("periodicals")
 152:     public Object periodical(@DomainMapping Integer shIdMapping, Integer tagId,@RequestUser(false) Long userId,
 153:                              @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
 154:         Map<String, Object> map = periodicalService.getWxPeriodicalList(shIdMapping, page, size, userId, tagId, "");
 155:         return ResponseUtil.ok(map);
 156:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.PeriodicalServiceImpl sig=getWxPeriodicalList(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/PeriodicalServiceImpl.java#L50-L66 incomingBranch=None
```java
  50:     @Override
  51:     public Map<String, Object> getWxPeriodicalList(Integer shId, Integer page, Integer size, Long userId, Integer tagId, String keyword) {
  52:         List<ZpPeriodical> list = getPeriodicalList(shId, page, size, tagId, keyword);
  53:         if (null == list || list.isEmpty()) {
  54:             return null;
  55:         }
  56:         setTagName(shId, list);
  57:         setPermission(shId, list);
  58:         list.forEach(e -> {
  59:             e.setResourcePath(null);
  60:             e.setPdfImg(null);
  61:         });
  62:         Map<String, Object> map = new HashMap<>();
  63:         map.put("list", list);
  64:         map.put("count", (int) PageInfo.of(list).getTotal());
  65:         return map;
  66:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.PeriodicalServiceImpl sig=getPeriodicalList(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/PeriodicalServiceImpl.java#L68-L89 incomingBranch=None
```java
  68:     private List<ZpPeriodical> getPeriodicalList(Integer shId, Integer page, Integer size, Integer tagId, String keyword) {
  69:         ZPExample example = new ZPExample(ZpPeriodical.class);
  70:         Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0)
  71:                 .andEqualTo("publishStatus", 1).andLessThanOrEqualTo("publishTime", new Date());
  72:         if (tagId != null) {
  73:             criteria.andEqualTo("tagId", tagId);
  74:         }
  75:         if (StringUtils.isNotBlank(keyword)) {
  76:             criteria.andLike("title", "%" + keyword + "%");
  77:         }
  78:         // 如果是官网就过滤掉需要会员身份以上才能看的电子会刊
  79:         example.selectProperties("id", "title", "thumbImg", "resourcePath", "publishTime", "pdfImg", "roleCode", "tagId", "publishStatus");
  80:         example.setOrderByClause("is_top desc,publish_time desc,id desc");
  81: 
  82:         List<XhyClassification> tagList = classificationService.getListByType(shId, ClassificationTypeEnum.PERIODICAL.getType(), null);
  83:         List<Integer> tagIdList = tagList.stream().map(XhyClassification::getId).collect(Collectors.toList());
  84:         if (tagId != null && !tagIdList.contains(tagId)) {
  85:             throw new ValidateException("该分类不存在");
  86:         }
  87:         PageHelper.startPage(page, size);
  88:         return periodicalMapper.selectByExample(example);
  89:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.PeriodicalServiceImpl sig=setTagName(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/PeriodicalServiceImpl.java#L188-L197 incomingBranch=None
```java
 188:     private void setTagName(Integer shId, List<ZpPeriodical> list) {
 189:         List<XhyClassification> tagList = classificationService.getListByType(shId, ClassificationTypeEnum.PERIODICAL.getType(), null);
 190:         Map<Integer, String> tagMap = tagList.stream().filter(e -> e.getTagName() != null)
 191:                 .collect(Collectors.toMap(XhyClassification::getId, XhyClassification::getTagName));
 192:         list.forEach(e -> {
 193:             if (e.getTagId() != null) {
 194:                 e.setTagName(tagMap.get(e.getTagId()));
 195:             }
 196:         });
 197:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.PeriodicalServiceImpl sig=setPermission(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/PeriodicalServiceImpl.java#L91-L97 incomingBranch=None
```java
  91:     private void setPermission(Integer shId, List<ZpPeriodical> list) {
  92:         Map<Integer, String> roleMap = roleService.getList(shId).stream().filter(e -> e.getRoleCode() < 4)
  93:                 .collect(Collectors.toMap(ZpRole::getRoleCode, ZpRole::getRoleName));
  94:         list.forEach(e -> {
  95:             e.setPermission(roleMap.getOrDefault(e.getRoleCode(), RoleLevelEnum.VISITOR.getDesc()));
  96:         });
  97:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.ClassificationServiceImpl sig=getListByType(java.lang.Integer,java.lang.Integer,java.lang.Boolean) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L38-L41 incomingBranch=None
```java
  38:     @Override
  39:     public List<XhyClassification> getListByType(Integer shId, Integer type, Boolean isShow) {
  40:         return getListByType(shId, type, null, isShow, null, null);
  41:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.RoleServiceImpl sig=getList(java.lang.Integer) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L33-L47 incomingBranch=None
```java
  33:     @Override
  34:     public List<ZpRole> getList(Integer shId) {
  35:         List<ZpRole> roleList = getRolesByShId(shId);
  36:         if (roleList == null || roleList.isEmpty()) {
  37:             List<ZpRole> list = getRolesByShId(0);
  38:             list.forEach(e -> {
  39:                 e.setShId(shId);
  40:                 e.setRoleCode(e.getRoleCode());
  41:                 e.setId(null);
  42:             });
  43:             roleMapper.batchInsertSelective(list);
  44:             return getRolesByShId(shId);
  45:         }
  46:         return roleList;
  47:     }
```

### [8] role=service depth=4 class=com.shy.db.service.impl.ClassificationServiceImpl sig=getListByType(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Boolean,java.lang.String,java.lang.String) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L43-L60 incomingBranch=None
```java
  43:     @Override
  44:     public List<XhyClassification> getListByType(Integer shId, Integer type, Integer parentId, Boolean isShow, String sortField, String sortType) {
  45:         ZPExample example = new ZPExample(XhyClassification.class);
  46:         Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("type", type)
  47:                 .andEqualTo("deleted", 0);
  48:         if (isShow != null && isShow) {
  49:             criteria.andEqualTo("isShow", 1);
  50:         }
  51:         if (parentId != null) {
  52:             criteria.andEqualTo("parentId", parentId);
  53:         }
  54:         if(CommonUtil.isBlank(sortField) || CommonUtil.isBlank(sortType)){
  55:             example.setOrderByClause("sort_order asc, id ");
  56:         }else{
  57:             example.setOrderByClause(sortField + " " + sortType);
  58:         }
  59:         return classificationMapper.selectByExample(example);
  60:     }
```

### [9] role=service depth=4 class=com.shy.db.service.impl.RoleServiceImpl sig=getRolesByShId(java.lang.Integer) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L209-L214 incomingBranch=None
```java
 209:     private List<ZpRole> getRolesByShId(Integer shId) {
 210:         ZPExample example = new ZPExample(ZpRole.class);
 211:         example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
 212:         example.setOrderByClause("role_code");
 213:         return roleMapper.selectByExample(example);
 214:     }
```
