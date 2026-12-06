# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::4e9efcaea735ad06`
- routeId: `4e9efcaea735ad06`
- service: `xhy-api`
- complexity: `BRANCHED`
- methods: POST
- declaredPath: `/admin/training/updateSection`
- resolvedPath: `/admin/training/updateSection`
- controller: `AdminTrainingCourseController`
- handlerSignature: `com.shy.admin.controller.AdminTrainingCourseController#updateSection(com.shy.db.entity.XhyTrainingSection,com.shy.common.auth.entity.XhyPrincipal)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminTrainingCourseController.java`
- handlerSummary: 编辑章节
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.login-info] @LoginInfo 完整登录主体 XhyPrincipal 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L21`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/LoginInfoResolver.java#L30-L57`、`xhy-common/src/main/java/com/shy/common/annotation/LoginInfo.java#L14-L18`
  - [tenant.body-sh-id-rewrite] 管理端请求体 TenantShIdBody.shId 登录租户覆盖；evidence: `xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L24-L28`、`xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L24-L86`、`xhy-common/src/main/java/com/shy/common/dto/TenantShIdBody.java#L10-L18`、`xhy-common/src/main/java/com/shy/common/annotation/KeepBodyShId.java#L15-L19`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| section | body | com.shy.db.entity.XhyTrainingSection | True |  |  |
| principal | context | com.shy.common.auth.entity.XhyPrincipal | False |  | auth.loginInfo |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 3 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（7 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L1407`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L1410`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L101`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L1407`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L1410`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L101`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_training_section, zp_training_course
- tablesWritten: xhy_training_section

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_training_section | operation=sectionMapper.selectByPrimaryKey(section.getId()) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L1408 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=write | sqlOp=DML | table=xhy_training_section | operation=sectionMapper.updateByPrimaryKeySelective(section) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L1421 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #3 | kind=read | sqlOp=SELECT | table=zp_training_course | operation=courseMapper.selectByExampleLimitOne(example) | branch=L1411 if (section.getCourseId() != null && !Objects.equals(section.getCourseId(),exist.getCourseId())) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L122 | via=dao-method-heuristic

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(section == null || section.getId() == null,"参数错误") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L1407
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(exist == null || !Objects.equals(exist.getShId(),shId),"未找到章节！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L1410
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1411 if (section.getCourseId() != null && !Objects.equals(section.getCourseId(),exist.getCourseId())) | snippet=AssertUtils.error(shId == null || courseId == null || courseId <= 0,"请选择课程") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L101
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1411 if (section.getCourseId() != null && !Objects.equals(section.getCourseId(),exist.getCourseId())) | snippet=AssertUtils.error(course == null,"未找到课程！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L103
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1411 if (section.getCourseId() != null && !Objects.equals(section.getCourseId(),exist.getCourseId())) | snippet=AssertUtils.error(contentCourse == null,"内容源课程不存在！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L109
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1411 if (section.getCourseId() != null && !Objects.equals(section.getCourseId(),exist.getCourseId())) | snippet=AssertUtils.error(course == null,"未找到课程！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L45
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1411 if (section.getCourseId() != null && !Objects.equals(section.getCourseId(),exist.getCourseId())) | snippet=AssertUtils.error(source.getContentSourceId() != null && source.getContentSourceId() > 0,"被引用的课程不能再引用其他课程") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L61

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_training_section ← operation=sectionMapper.updateByPrimaryKeySelective(section) callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L1421

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 1 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminTrainingCourseController sig=updateSection(com.shy.db.entity.XhyTrainingSection,com.shy.common.auth.entity.XhyPrincipal) file=xhy-api/src/main/java/com/shy/admin/controller/AdminTrainingCourseController.java#L87-L93 incomingBranch=None
```java
  87:     @PostMapping("updateSection")
  88:     @Operation(summary="编辑章节")
  89:     public Object updateSection(@RequestBody XhyTrainingSection section, @LoginInfo XhyPrincipal principal) {
  90:         // 协会取登录主体，Service 内按库校验章节原归属
  91:         trainingService.updateSection(principal.getShId(), section);
  92:         return ResponseUtil.ok();
  93:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.TrainingServiceImpl sig=updateSection(java.lang.Integer,com.shy.db.entity.XhyTrainingSection) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L1405-L1422 incomingBranch=None
```java
1405:     @Override
1406:     public void updateSection(Integer shId, XhyTrainingSection section) {
1407:         AssertUtils.error(section == null || section.getId() == null, "参数错误");
1408:         XhyTrainingSection exist = sectionMapper.selectByPrimaryKey(section.getId());
1409:         // 章节归属按库校验：不是本协会的章节一律按「未找到」拒绝，避免靠 id 改别人的数据
1410:         AssertUtils.error(exist == null || !Objects.equals(exist.getShId(), shId), "未找到章节！");
1411:         if (section.getCourseId() != null && !Objects.equals(section.getCourseId(), exist.getCourseId())) {
1412:             // 带课程 id 的保存同样落到内容源课程，且目标课程必须在登录协会内
1413:             ZpTrainingCourse contentCourse = courseContentResolver.getContentCourse(shId, section.getCourseId());
1414:             section.setCourseId(contentCourse.getId());
1415:         } else {
1416:             // 课程未变：置空后 selective 会跳过，避免把章节改挂到请求体里的课程
1417:             section.setCourseId(null);
1418:         }
1419:         // shId 一律不允许由请求体改（selective 跳过 null）
1420:         section.setShId(null);
1421:         sectionMapper.updateByPrimaryKeySelective(section);
1422:     }
```

### [3] role=component depth=2 class=com.shy.db.service.support.CourseContentResolver sig=getContentCourse(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L95-L111 incomingBranch=L1411 if (section.getCourseId() != null && !Objects.equals(section.getCourseId(),exist.getCourseId()))
```java
  95:     /**
  96:      * 取内容课程实体（容器课程 id 也返回真正的内容课程）：供写入侧同时校验归属并回填 shId。
  97:      * 与只读的 resolveByCourseId 不同，这里课程不存在直接报错，避免把数据写到不存在的课程上。
  98:      * shId 必须来自登录主体：课程不属于该协会时一律按「未找到」拒绝，杜绝跨协会写入。
  99:      */
 100:     public ZpTrainingCourse getContentCourse(Integer shId, Long courseId) {
 101:         AssertUtils.error(shId == null || courseId == null || courseId <= 0, "请选择课程");
 102:         ZpTrainingCourse course = getCourse(shId, courseId);
 103:         AssertUtils.error(course == null, "未找到课程！");
 104:         Long contentCourseId = resolve(course);
 105:         if (contentCourseId.equals(course.getId())) {
 106:             return course;
 107:         }
 108:         ZpTrainingCourse contentCourse = getCourse(shId, contentCourseId);
 109:         AssertUtils.error(contentCourse == null, "内容源课程不存在！");
 110:         return contentCourse;
 111:     }
```

### [4] role=component depth=3 class=com.shy.db.service.support.CourseContentResolver sig=getCourse(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L113-L123 incomingBranch=L1411 if (section.getCourseId() != null && !Objects.equals(section.getCourseId(),exist.getCourseId()))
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

### [5] role=component depth=3 class=com.shy.db.service.support.CourseContentResolver sig=resolve(com.shy.db.entity.ZpTrainingCourse) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L40-L64 incomingBranch=L1411 if (section.getCourseId() != null && !Objects.equals(section.getCourseId(),exist.getCourseId()))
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
