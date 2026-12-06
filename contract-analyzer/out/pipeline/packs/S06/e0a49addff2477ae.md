# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::e0a49addff2477ae`
- routeId: `e0a49addff2477ae`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/${minaCp.name}/training/courseList`
- resolvedPath: `/mina/training/courseList`
- controller: `WxTrainingCourseController`
- handlerSignature: `com.shy.wx.controller.WxTrainingCourseController#courseList(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxTrainingCourseController.java`
- handlerSummary: 获取课程列表
- authLevel: `mina_bearer_or_legacy`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
- keyCrosscutting:
  - [ratelimit.global-ip-uri] 全局 IP+URI 频控与官网关闭开关过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L45-L48`、`xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L33-L179`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L66`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L181`
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.mina-anonymous] 会员端 /mina/** 匿名准入；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.request-user] @RequestUser 当前登录用户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L20`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestUserResolver.java#L31-L70`、`xhy-common/src/main/java/com/shy/common/annotation/RequestUser.java#L14-L23`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | query | java.lang.Integer | True |  |  |
| userId | context | java.lang.Long | False |  | auth.user |
| page | query | java.lang.Integer | True |  |  |
| size | query | java.lang.Integer | True |  |  |
| tagId | query | java.lang.Integer | False |  |  |
| title | query | java.lang.String | False |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_classification, xhy_sign_up_info, xhy_sign_up_user, zp_training_course
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_training_course | operation=courseMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L217 | via=SelectByExampleMapper.selectByExample
- #2 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=trainingSignUpMapper.getRecordsByUserIdAndSubjectIds(userId,subjectIds,type) | branch=L963 if (userId != 0) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingSignUserServiceImpl.java#L40 | xmlEvidence=xhy-biz/xhy-biz-training/src/main/resources/com/shy/db/dao/TrainingSignUpMapper.xml#L88-104 | dynamicTags=foreach
- #3 | kind=read | sqlOp=SELECT | table=xhy_sign_up_info | operation=trainingSignUpMapper.getRecordsByUserIdAndSubjectIds(userId,subjectIds,type) | branch=L963 if (userId != 0) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingSignUserServiceImpl.java#L40 | xmlEvidence=xhy-biz/xhy-biz-training/src/main/resources/com/shy/db/dao/TrainingSignUpMapper.xml#L88-104 | dynamicTags=foreach
- #4 | kind=read | sqlOp=SELECT | table=xhy_classification | operation=classificationMapper.selectByExample(example) | branch=L206 if (tagId != null && tagId > 0) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L368 | via=SelectByExampleMapper.selectByExample
- #5 | kind=read | sqlOp=SELECT | table=xhy_classification | operation=classificationMapper.selectByExample(example) | branch=L1190 if (tag.getParentId() != null && tag.getParentId() == 0) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L59 | via=SelectByExampleMapper.selectByExample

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
- 本接口共 4 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxTrainingCourseController sig=courseList(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String) file=xhy-api/src/main/java/com/shy/wx/controller/WxTrainingCourseController.java#L39-L46 incomingBranch=None
```java
  39:     @GetMapping("courseList")
  40:     @Operation(summary = "获取课程列表")
  41:     public Object courseList(@RequestParam Integer shId, @RequestUser(false) Long userId, @RequestParam Integer page,
  42:                              @RequestParam Integer size, Integer tagId, String title) {
  43:         Map<String, Object> courseList = trainingService.getCourseListByUser(shId, userId, page, size, tagId, title);
  44: 
  45:         return ResponseUtil.ok(courseList);
  46:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.TrainingServiceImpl sig=getCourseListByUser(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L956-L977 incomingBranch=None
```java
 956:     @Override
 957:     public Map<String, Object> getCourseListByUser(Integer shId, Long userId, Integer page, Integer size, Integer tagId, String title) {
 958:         PageHelper.startPage(page, size);
 959:         List<ZpTrainingCourse> courses = getTrainingCoursesByShId(shId, true, title, true, tagId);
 960:         if (courses.isEmpty()) {
 961:             return new HashMap<>(0);
 962:         }
 963:         if (userId != 0) {
 964:             List<Long> courseIds = courses.stream().map(ZpTrainingCourse::getId).collect(Collectors.toList());
 965:             Map<Long, XhySignUpUser> userMap = trainingSignUserService.getRecordsByUserIdAndSubjectIds(userId, courseIds, 2);
 966:             courses.forEach(e -> {
 967:                 XhySignUpUser signUpUser = userMap.get(e.getId());
 968:                 e.setPayed(signUpUser != null);
 969:                 e.setExpireTime(signUpUser != null ? signUpUser.getExpireTime() : null);
 970:             });
 971:         }
 972: 
 973:         Map<String, Object> map = new HashMap<>();
 974:         map.put("total", ((int) PageInfo.of(courses).getTotal()));
 975:         map.put("list", courses);
 976:         return map;
 977:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.TrainingServiceImpl sig=getTrainingCoursesByShId(java.lang.Integer,java.lang.Boolean,java.lang.String,java.lang.Boolean,java.lang.Integer) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L182-L221 incomingBranch=None
```java
 182:     /**
 183:      * 小程序查询 需要过滤 截止时间
 184:      */
 185:     private List<ZpTrainingCourse> getTrainingCoursesByShId(Integer shId, Boolean publishStatus, String title, Boolean isWxApp, Integer tagId) {
 186:         ZPExample example = new ZPExample(ZpTrainingCourse.class);
 187:         Example.Criteria criteria = example.or().andEqualTo("shId", shId)
 188:                 .andEqualTo("isPackage", 0)
 189:                 .andEqualTo("deleted", 0);
 190:         if (publishStatus != null) {
 191:             if (publishStatus) {
 192:                 // 没到截止时间且 publishStatus 为上线
 193:                 example.and().andIsNull("endTime").orGreaterThanOrEqualTo("endTime", new Date());
 194:                 example.and().andEqualTo("publishStatus", 1);
 195:             } else {
 196:                 // 到了截止时间 或者 publishStatus 为下线
 197:                 example.and().andIsNotNull("endTime").andLessThanOrEqualTo("endTime", new Date()).orEqualTo("publishStatus", 0);
 198:             }
 199:         }
 200:         if (StringUtils.isNotBlank(title)) {
 201:             criteria.andLike("title", "%" + title + "%");
 202:         }
 203:         if (tagId != null && tagId == -1) {
 204:             // 官网：仅无分类课程
 205:             criteria.andCondition("(tag_id is null or tag_id = 0)");
 206:         } else if (tagId != null && tagId > 0) {
 207:             List<Integer> tagIds = resolveTagIdsForFilter(shId, tagId);
 208:             String findInSet = tagIds.stream()
 209:                     .map(id -> "FIND_IN_SET(" + id + ", tag_id)")
 210:                     .collect(Collectors.joining(" or "));
 211:             criteria.andCondition("(" + findInSet + ")");
 212:         }
 213:         if (isWxApp) {
 214:             example.and().andIsNull("endTime").orGreaterThanOrEqualTo("endTime", new Date());
 215:         }
 216:         example.setOrderByClause("sort_order");
 217:         List<ZpTrainingCourse> courses = courseMapper.selectByExample(example);
 218:         //列表置空富文本
 219:         courses.forEach(e -> e.setDescription(null));
 220:         return courses;
 221:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.TrainingSignUserServiceImpl sig=getRecordsByUserIdAndSubjectIds(java.lang.Long,java.util.List,int) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingSignUserServiceImpl.java#L38-L43 incomingBranch=L963 if (userId != 0)
```java
  38:     @Override
  39:     public Map<Long, XhySignUpUser> getRecordsByUserIdAndSubjectIds(Long userId, List<Long> subjectIds, int type) {
  40:         List<XhySignUpUser> signUpUsers = trainingSignUpMapper.getRecordsByUserIdAndSubjectIds(userId, subjectIds, type);
  41:         return signUpUsers.stream().collect(Collectors.toMap(XhySignUpUser::getSubjectId, e -> e, (a, b) ->
  42:                 a.getRegistrationTime().after(b.getRegistrationTime()) ? a : b));
  43:     }
```

### [5] role=service depth=3 class=com.shy.db.service.impl.TrainingServiceImpl sig=resolveTagIdsForFilter(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L1181-L1204 incomingBranch=L206 if (tagId != null && tagId > 0)
```java
1181:     /**
1182:      * 小程序按分类筛选：一级分类含子级时匹配该级及其全部二级 tagId
1183:      */
1184:     private List<Integer> resolveTagIdsForFilter(Integer shId, Integer tagId) {
1185:         List<XhyClassification> tags = classificationService.getTagByIds(Collections.singletonList(tagId));
1186:         if (tags.isEmpty()) {
1187:             return Collections.singletonList(tagId);
1188:         }
1189:         XhyClassification tag = tags.get(0);
1190:         if (tag.getParentId() != null && tag.getParentId() == 0) {
1191:             List<XhyClassification> all = classificationService.getListByType(shId, ClassificationTypeEnum.TRAINING.getType(), null, null, null, null);
1192:             List<Integer> childIds = all.stream()
1193:                     .filter(e -> tagId.equals(e.getParentId()))
1194:                     .map(XhyClassification::getId)
1195:                     .collect(Collectors.toList());
1196:             if (CollUtil.isNotEmpty(childIds)) {
1197:                 List<Integer> result = new ArrayList<>(childIds.size() + 1);
1198:                 result.add(tagId);
1199:                 result.addAll(childIds);
1200:                 return result;
1201:             }
1202:         }
1203:         return Collections.singletonList(tagId);
1204:     }
```

### [6] role=service depth=4 class=com.shy.db.service.impl.ClassificationServiceImpl sig=getTagByIds(java.util.List) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L361-L369 incomingBranch=L206 if (tagId != null && tagId > 0)
```java
 361:     @Override
 362:     public List<XhyClassification> getTagByIds(List<? extends Number> usedTagId) {
 363:         if (usedTagId.isEmpty()) {
 364:             return new ArrayList<>(0);
 365:         }
 366:         ZPExample example = new ZPExample(XhyClassification.class);
 367:         example.or().andEqualTo("deleted", 0).andIn("id", usedTagId);
 368:         return classificationMapper.selectByExample(example);
 369:     }
```

### [7] role=service depth=4 class=com.shy.db.service.impl.ClassificationServiceImpl sig=getListByType(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Boolean,java.lang.String,java.lang.String) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L43-L60 incomingBranch=L1190 if (tag.getParentId() != null && tag.getParentId() == 0)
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
