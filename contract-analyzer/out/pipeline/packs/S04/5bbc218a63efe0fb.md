# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::5bbc218a63efe0fb`
- routeId: `5bbc218a63efe0fb`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/mms/onlineClassroom/list`
- resolvedPath: `/mms/onlineClassroom/list`
- controller: `MmsTrainingController`
- handlerSignature: `com.shy.mms.controller.MmsTrainingController#list(java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Long,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/mms/controller/MmsTrainingController.java`
- handlerSummary: 
- authLevel: `bearer_token_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.request-user] @RequestUser 当前登录用户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L20`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestUserResolver.java#L31-L70`、`xhy-common/src/main/java/com/shy/common/annotation/RequestUser.java#L14-L23`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | query | java.lang.Integer | True |  |  |
| page | query | java.lang.Integer | False | 1 |  |
| courseId | query | java.lang.Long | False | 0 |  |
| type | query | java.lang.Integer | False |  |  |
| size | query | java.lang.Integer | False | 10 |  |
| categorySn | query | java.lang.Integer | False |  |  |
| title | query | java.lang.String | False |  |  |
| userId | context | java.lang.Long | False |  | auth.user |
| sectionId | query | java.lang.Long | False |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（2 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L45`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L61`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L45`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L61`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: zp_article_interactive, zp_online_classroom, zp_training_course
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_online_classroom | operation=onlineClassroomMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L152 | via=SelectByExampleMapper.selectByExample
- #2 | kind=read | sqlOp=SELECT | table=zp_article_interactive | operation=articleInteractiveMapper.getArticleInteractiveDataByTypeAndIds(shId,ids,type) | branch=L81 if (userId == 0) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L264 | xmlEvidence=xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/ZpArticleInteractiveMapper.xml#L51-69 | dynamicTags=foreach
- #3 | kind=read | sqlOp=SELECT | table=zp_article_interactive | operation=articleInteractiveMapper.getArticleInteractiveDifDataByTypeAndIds(shId,ids,type) | branch=L81 if (userId == 0) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L266 | xmlEvidence=xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/ZpArticleInteractiveMapper.xml#L70-87 | dynamicTags=foreach
- #4 | kind=read | sqlOp=SELECT | table=zp_article_interactive | operation=articleInteractiveMapper.selectByExample(example) | branch=L86 if (userId > 0) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L335 | via=SelectByExampleMapper.selectByExample
- #5 | kind=read | sqlOp=SELECT | table=zp_training_course | operation=courseMapper.selectByExampleLimitOne(example) | branch=L108 if (queryCourseId != null && queryCourseId > 0) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L122 | via=dao-method-heuristic

### outboundFeign（跨服务 Feign 调用）
- #1 | client=com.shy.common.client.InfoClient | method=getByCategorySns(java.lang.Integer,java.util.List,java.lang.Integer,int) | targetApp=xhy-info-service | path=/info/server/category/getByCategorySns | branch=L74 if (courseId == 0L) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L76
- #2 | client=com.shy.common.client.InfoClient | method=getLeaveList(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,int) | targetApp=xhy-info-service | path=/info/server/category/getLeaveList | branch=L116 if (categorySn != null) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L117
- #3 | client=com.shy.common.client.InfoClient | method=getByCategorySn(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer) | targetApp=xhy-info-service | path=/info/server/category/getByCategorySn | branch=L116 if (categorySn != null) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L119

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L108 if (queryCourseId != null && queryCourseId > 0) | snippet=AssertUtils.error(course == null,"未找到课程！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L45
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L108 if (queryCourseId != null && queryCourseId > 0) | snippet=AssertUtils.error(source.getContentSourceId() != null && source.getContentSourceId() > 0,"被引用的课程不能再引用其他课程") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L61

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- （tablesWritten 为空，无需 db_write 条目）

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- InfoClient.getByCategorySns path=/info/server/category/getByCategorySns app=xhy-info-service callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L76 branch=L74 if (courseId == 0L)
- InfoClient.getLeaveList path=/info/server/category/getLeaveList app=xhy-info-service callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L117 branch=L116 if (categorySn != null)
- InfoClient.getByCategorySn path=/info/server/category/getByCategorySn app=xhy-info-service callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L119 branch=L116 if (categorySn != null)

### C. 条件锚点（重要）
- 本接口共 7 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.mms.controller.MmsTrainingController sig=list(java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Long,java.lang.Long) file=xhy-api/src/main/java/com/shy/mms/controller/MmsTrainingController.java#L99-L105 incomingBranch=None
```java
  99:     @GetMapping("/onlineClassroom/list")
 100:     public Object list(@RequestParam Integer shId, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "0") Long courseId,
 101:                        Integer type, @RequestParam(defaultValue = "10") Integer size, Integer categorySn, String title, @RequestUser Long userId, Long sectionId) {
 102:         Map<String, Object> map = onlineClassroomService.getList(shId, categorySn, title, 1, courseId, userId, page, size, type, sectionId);
 103: 
 104:         return ResponseUtil.ok(map);
 105:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.OnlineClassroomServiceImpl sig=getList(java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L62-L100 incomingBranch=None
```java
  62:     @Override
  63:     public Map<String, Object> getList(Integer shId, Integer categorySn, String title, Integer publishStatus,
  64:                                        Long courseId, Long userId, Integer page, Integer size, Integer type, Long sectionId) {
  65: 
  66:         List<ZpOnlineClassroom> onlineClassrooms = getOnlineClassrooms(shId, categorySn, sectionId, title, publishStatus, courseId, type, page, size);
  67: 
  68:         Map<String, Object> map = new HashMap<>();
  69: 
  70:         if (onlineClassrooms.isEmpty()) {
  71:             return map;
  72:         }
  73: 
  74:         if (courseId == 0L) {
  75:             List<Integer> categorySns = onlineClassrooms.stream().map(ZpOnlineClassroom::getCategorySn).collect(Collectors.toList());
  76:             Map<Integer, CategoryBo> categoryMap = infoClient.getByCategorySns(shId, categorySns, 0, 2);
  77:             onlineClassrooms.forEach(e -> e.setCategoryName(categoryMap.getOrDefault(e.getCategorySn(), new CategoryBo()).getCategoryName()));
  78:         }
  79: 
  80:         List<Long> subjectIds = onlineClassrooms.stream().map(ZpOnlineClassroom::getId).collect(Collectors.toList());
  81:         if (userId == 0) {
  82:             Map<Long, ArticleInteractiveData> interactiveDataMap = articleInteractiveService.getDataByTypeAndArticleIds(shId, 7, subjectIds);
  83:             onlineClassrooms.forEach(e -> e.setViewCount(interactiveDataMap.getOrDefault(e.getId(),new ArticleInteractiveData()).getViews()));
  84:         }
  85:         //查询视频已观看时长
  86:         if (userId > 0) {
  87:             // 模型 2：观看进度按「学员报名课程 + 课时」隔离，同一课时在引用课程里要各记一份
  88:             Map<Long, ZpArticleInteractive> viewsMap = articleInteractiveService.getByArticleIdsAndUserId(
  89:                     subjectIds, userId, shId, 7, courseId);
  90:             onlineClassrooms.forEach(e -> {
  91:                 ZpArticleInteractive views = viewsMap.getOrDefault(e.getId(), new ZpArticleInteractive());
  92:                 e.setDuration(views.getDuration());
  93:                 e.setHoursAdd(views.getHoursAdd());
  94:             });
  95:         }
  96: 
  97:         map.put("list", onlineClassrooms);
  98:         map.put("total", ((int) PageInfo.of(onlineClassrooms).getTotal()));
  99:         return map;
 100:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.OnlineClassroomServiceImpl sig=getOnlineClassrooms(java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.String,java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L102-L153 incomingBranch=None
```java
 102:     @Override
 103:     public List<ZpOnlineClassroom> getOnlineClassrooms(Integer shId, Integer categorySn, Long sectionId, String title,
 104:                                                        Integer publishStatus, Long courseId, Integer type,
 105:                                                        Integer page, Integer size) {
 106:         // 引用课程按「内容源课程」取课时，入参仍是调用方手里的原课程 id
 107:         Long queryCourseId = courseId;
 108:         if (queryCourseId != null && queryCourseId > 0) {
 109:             queryCourseId = courseContentSourceSpi.resolveContentCourseId(shId, queryCourseId);
 110:         }
 111:         ZPExample example = new ZPExample(ZpOnlineClassroom.class);
 112:         Example.Criteria criteria = example.or().andEqualTo("shId", shId)
 113:                 .andEqualTo("courseId", queryCourseId)
 114:                 .andEqualTo("deleted", 0);
 115:         boolean isLeave = courseId > 0;
 116:         if (categorySn != null) {
 117:             List<Integer> leaveList = infoClient.getLeaveList(shId, 0, Constants.PUBLISH_TERM_ALL,
 118:                     categorySn, 2);
 119:             CategoryBo categoryBo = infoClient.getByCategorySn(shId, categorySn, 0, 2);
 120:             isLeave = categoryBo == null || categoryBo.getIsList() == 1;
 121: 
 122:             // 如果查不出其下级 就只查他自己
 123:             if (leaveList == null || leaveList.isEmpty()) {
 124:                 leaveList = Collections.singletonList(categorySn);
 125:             }
 126:             criteria.andIn("categorySn", leaveList);
 127:         }
 128:         if (sectionId != null) {
 129:             criteria.andEqualTo("sectionId", sectionId);
 130:         }
 131:         if (StringUtils.isNotBlank(title)) {
 132:             criteria.andLike("title", "%" + title + "%");
 133:         }
 134:         //小程序端视频号和视频在同一列表展示，排除文件类型
 135:         if (type != null) {
 136:             criteria.andEqualTo("type", type);
 137:         }else {
 138:             criteria.andNotEqualTo("type", 4);
 139:         }
 140: 
 141:         if (publishStatus != null) {
 142:             criteria.andEqualTo("publishStatus", publishStatus);
 143:         }
 144:         if (isLeave) {
 145:             example.setOrderByClause("sort_order,  publish_time desc,id");
 146:         } else {
 147:             example.setOrderByClause("publish_time desc,id");
 148:         }
 149:         if(page != null && size != null) {
 150:             PageHelper.startPage(page, size);
 151:         }
 152:         return onlineClassroomMapper.selectByExample(example);
 153:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.ArticleInteractiveServiceImpl sig=getDataByTypeAndArticleIds(java.lang.Integer,int,java.util.List) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L261-L280 incomingBranch=L81 if (userId == 0)
```java
 261:     @Override
 262:     public Map<Long, ArticleInteractiveData> getDataByTypeAndArticleIds(Integer shId, int type, List<Long> ids) {
 263:         //所有浏览和点赞数据
 264:         List<ArticleInteractiveData> dataList = articleInteractiveMapper.getArticleInteractiveDataByTypeAndIds(shId, ids, type);
 265:         //虚构的浏览和点赞数据，console手动调整数据时会生成
 266:         List<ArticleInteractiveData> difData = articleInteractiveMapper.getArticleInteractiveDifDataByTypeAndIds(shId, ids, type);
 267:         Map<Long, ArticleInteractiveData> difMap = difData.stream().collect(Collectors.toMap(ArticleInteractiveData::getArticleId, e -> e));
 268:         dataList.forEach(e -> {
 269:             ArticleInteractiveData dif = difMap.get(e.getArticleId());
 270:             //设置实际数据
 271:             //浏览和点赞数据减去虚构数据 = 实际数据
 272:             e.setViews(e.getViewsDisplay());
 273:             e.setLikes(e.getLikesDisplay());
 274:             if (dif != null) {
 275:                 e.setViews(e.getViews() - dif.getViewDif());
 276:                 e.setLikes(e.getLikes() - dif.getLikesDif());
 277:             }
 278:         });
 279:         return dataList.stream().collect(Collectors.toMap(ArticleInteractiveData::getArticleId, e -> e));
 280:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.ArticleInteractiveServiceImpl sig=getByArticleIdsAndUserId(java.util.List,java.lang.Long,java.lang.Integer,int,java.lang.Long) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L325-L336 incomingBranch=L86 if (userId > 0)
```java
 325:     @Override
 326:     public Map<Long, ZpArticleInteractive> getByArticleIdsAndUserId(List<Long> subjectIds, Long userId, Integer shId,
 327:                                                                    int type, Long courseId) {
 328:         ZPExample example = new ZPExample(ZpArticleInteractive.class);
 329:         Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0)
 330:                 .andEqualTo("userId", userId).andIn("articleId", subjectIds).andEqualTo("type", type);
 331:         // 模型 2：按学员报名课程取进度（0 = 在线课堂课时），同一课时在引用课程里显示各自进度
 332:         if (courseId != null) {
 333:             criteria.andEqualTo("courseId", courseId);
 334:         }
 335:         return articleInteractiveMapper.selectByExample(example).stream().collect(Collectors.toMap(ZpArticleInteractive::getArticleId, e -> e, (a, b) -> a));
 336:     }
```

### [6] role=service depth=3 class=com.shy.db.training.spi.CourseContentSourceSpiImpl sig=resolveContentCourseId(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/training/spi/CourseContentSourceSpiImpl.java#L19-L30 incomingBranch=L108 if (queryCourseId != null && queryCourseId > 0)
```java
  19:     @Override
  20:     public Long resolveContentCourseId(Integer shId, Long courseId) {
  21:         if (courseId == null || courseId <= 0) {
  22:             return courseId;
  23:         }
  24:         // 读链路容错：课程不存在（已删/脏 id）时按原 id 返回，保持原查询结果为空而不是抛异常
  25:         ZpTrainingCourse course = courseContentResolver.getCourse(shId, courseId);
  26:         if (course == null) {
  27:             return courseId;
  28:         }
  29:         return courseContentResolver.resolve(course);
  30:     }
```

### [7] role=component depth=4 class=com.shy.db.service.support.CourseContentResolver sig=getCourse(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L113-L123 incomingBranch=L108 if (queryCourseId != null && queryCourseId > 0)
```java
 113:     /**
 114:      * 按协会 + 课程 id 取未删除课程，租户条件不能省。
 115:      */
 116:     public ZpTrainingCourse getCourse(Integer shId, Long courseId) {
 117:         if (shId == null || courseId == null || courseId <= 0) {
 118:             return null;
 119:         }
 120:         ZPExample example = new ZPExample(ZpTrainingCourse.class);
 121:         example.or().andEqualTo("shId", shId).andEqualTo("id", courseId).andEqualTo("deleted", false);
 122:         return courseMapper.selectByExampleLimitOne(example);
 123:     }
```

### [8] role=component depth=4 class=com.shy.db.service.support.CourseContentResolver sig=resolve(com.shy.db.entity.ZpTrainingCourse) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L40-L64 incomingBranch=L108 if (queryCourseId != null && queryCourseId > 0)
```java
  40:     /**
  41:      * 已有课程对象时直接解析，省一次查询（内容源课程仍需回查校验同协会/未删除/一级引用）。
  42:      * 内容源课程已删时按自有内容返回自身 id，不抛异常：引用失效不能把读接口整页打挂。
  43:      */
  44:     public Long resolve(ZpTrainingCourse course) {
  45:         AssertUtils.error(course == null, "未找到课程！");
  46:         Long sourceCourseId = course.getContentSourceId();
  47:         if (sourceCourseId == null || sourceCourseId <= 0) {
  48:             // 自有内容：课时/章节直接挂在自身课程下
  49:             return course.getId();
  50:         }
  51:         ZpTrainingCourse source = getCourse(course.getShId(), sourceCourseId);
  52:         if (source == null) {
  53:             // 内容源课程已被删除（历史脏数据，或从编辑类接口直接写 deleted 绕过删除校验）：
  54:             // 读链路不再抛错，按「自有内容（当前为空）」返回，否则章节、课时、会议、学时等所有
  55:             // 依赖内容归属的接口都会整页打不开。脏的 content_source_id 由管理端取消引用或存量脚本清理
  56:             log.warn("课程内容引用失效，按自有内容返回：shId={}, courseId={}, contentSourceId={}",
  57:                     course.getShId(), course.getId(), sourceCourseId);
  58:             return course.getId();
  59:         }
  60:         // 只允许一级引用：源课程自己不能再引用别人，否则同一份内容会被二次归属
  61:         AssertUtils.error(source.getContentSourceId() != null && source.getContentSourceId() > 0,
  62:                 "被引用的课程不能再引用其他课程");
  63:         return source.getId();
  64:     }
```
