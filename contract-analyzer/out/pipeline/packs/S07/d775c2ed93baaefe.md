# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::d775c2ed93baaefe`
- routeId: `d775c2ed93baaefe`
- service: `xhy-api`
- complexity: `SIMPLE_CRUD`
- methods: GET
- declaredPath: `/admin/chamber_branch/listWithOutSettledChamber`
- resolvedPath: `/admin/chamber_branch/listWithOutSettledChamber`
- controller: `AdminChamberBranchController`
- handlerSignature: `com.shy.admin.controller.AdminChamberBranchController#getListWithOutSettledChamber(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminChamberBranchController.java`
- handlerSummary: 获取不包含入驻商会的分支机构列表，分页
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | context | java.lang.Integer | False |  | tenant.shId |
| branchType | query | java.lang.Integer | False |  |  |
| tagId | query | java.lang.Integer | False |  |  |
| branchName | query | java.lang.String | False |  |  |
| page | query | java.lang.Integer | False | 1 |  |
| size | query | java.lang.Integer | False | 10 |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 3 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_classification, zp_chamber_branch
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L169 | via=SelectByExampleMapper.selectByExample
- #2 | kind=read | sqlOp=SELECT | table=xhy_classification | operation=classificationMapper.selectByExample(example) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L324 | via=SelectByExampleMapper.selectByExample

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
- 0, 426, 445

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminChamberBranchController sig=getListWithOutSettledChamber(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminChamberBranchController.java#L40-L46 incomingBranch=None
```java
  40:     @GetMapping("/listWithOutSettledChamber")
  41:     @Operation(summary = "获取不包含入驻商会的分支机构列表，分页")
  42:     public Object getListWithOutSettledChamber(@RequestShId Integer shId, Integer branchType, Integer tagId, String branchName,
  43:                                                @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
  44:         Map<String, Object> map = chamberBranchService.getListWithOutSettledChamber(shId, branchType, tagId, branchName, page, size);
  45:         return ResponseUtil.ok(map);
  46:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ChamberBranchServiceImpl sig=getListWithOutSettledChamber(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L121-L130 incomingBranch=None
```java
 121:     @Override
 122:     public Map<String, Object> getListWithOutSettledChamber(Integer shId, Integer branchType, Integer tagId, String branchName, Integer page, Integer size) {
 123:         PageHelper.startPage(page, size);
 124:         List<TkChamberBranch> list = getChamberBranches(shId, branchType, branchName, tagId);
 125:         setTagName(shId, list);
 126:         Map<String, Object> map = new HashMap<>();
 127:         map.put("list", list);
 128:         map.put("count", (int) PageInfo.of(list).getTotal());
 129:         return map;
 130:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ChamberBranchServiceImpl sig=getChamberBranches(java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L143-L145 incomingBranch=None
```java
 143:     private List<TkChamberBranch> getChamberBranches(Integer shId, Integer branchType, String branchName, Integer tagId) {
 144:         return queryChamberBranches(shId, branchType, branchName, tagId, false);
 145:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.ChamberBranchServiceImpl sig=setTagName(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L173-L185 incomingBranch=None
```java
 173:     private void setTagName(Integer shId, List<TkChamberBranch> list) {
 174:         List<Integer> ids = list.stream().map(TkChamberBranch::getTagId).filter(Objects::nonNull).collect(Collectors.toList());
 175:         Map<Integer, String> tagNameIdMap = classificationService.getTagNameByIds(shId, ids);
 176:         list.forEach(e -> {
 177:             Integer tagId = e.getTagId();
 178:             if (tagId == null) {
 179:                 e.setTagName("");
 180:             } else {
 181:                 String tagName = tagNameIdMap.get(tagId);
 182:                 e.setTagName(tagName == null ? "" : tagName);
 183:             }
 184:         });
 185:     }
```

### [5] role=service depth=3 class=com.shy.db.service.impl.ChamberBranchServiceImpl sig=queryChamberBranches(java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer,boolean) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L151-L170 incomingBranch=None
```java
 151:     private List<TkChamberBranch> queryChamberBranches(Integer shId, Integer branchType, String branchName, Integer tagId, boolean onlineOnly) {
 152:         ZPExample example = new ZPExample(TkChamberBranch.class);
 153:         Example.Criteria criteria = example.or().andEqualTo("shId", shId)
 154:                 .andEqualTo("deleted", 0).andNotEqualTo("branchType", 3);
 155:         if (onlineOnly) {
 156:             criteria.andCondition(UPLINE_ONLINE_CONDITION);
 157:         }
 158:         if (branchType != null) {
 159:             criteria.andEqualTo("branchType", branchType);
 160:         }
 161:         if (branchName != null) {
 162:             criteria.andLike("branchName", "%" + branchName + "%");
 163:         }
 164:         if (tagId != null) {
 165:             criteria.andEqualTo("tagId", tagId);
 166:         }
 167:         example.setOrderByClause("branch_type,sort_order");
 168: 
 169:         return chamberBranchMapper.selectByExample(example);
 170:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.ClassificationServiceImpl sig=getTagNameByIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L316-L326 incomingBranch=None
```java
 316:     @Override
 317:     public Map<Integer, String> getTagNameByIds(Integer shId, List<Integer> ids) {
 318:         if (ids.isEmpty()) {
 319:             return new HashMap<>(0);
 320:         }
 321:         ZPExample example = new ZPExample(XhyClassification.class);
 322:         example.or().andEqualTo("shId", shId)
 323:                 .andEqualTo("deleted", 0).andIn("id", ids);
 324:         List<XhyClassification> tagList = classificationMapper.selectByExample(example);
 325:         return tagList.stream().collect(Collectors.toMap(XhyClassification::getId, XhyClassification::getTagName));
 326:     }
```
