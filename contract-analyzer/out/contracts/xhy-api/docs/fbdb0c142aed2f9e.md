# `POST /mina/onlineClassroom/addClassHours` — addClassHours

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `fbdb0c142aed2f9e` |
| 声明路径模板 | `/${minaCp.name}/onlineClassroom/addClassHours` |
| 解析后路径 | `/mina/onlineClassroom/addClassHours` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxOnlineClassroomController#addClassHours(java.lang.Long,java.lang.Long,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxOnlineClassroomController.java#L49-L55` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：55） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 80 | `paramInjection` | `param.request-user` | 服务端从登录会话自动向标注 @RequestUser 的 Long 形参注入当前用户 userId（调用方无需也不能通过请求参数伪造）；value=true 时要求已登录且已绑定用户，value=false 时游客默认注入 0L。 |
| 90 | `other` | `aop.log-info-init` | 在匹配控制器方法执行前将客户端 IP（IpUtil.getClientIp()）写入 SLF4J MDC 的 ip 键，方法结束（含异常）后清空整个线程 MDC；不拦截请求，不修改请求或响应。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 95 | `other` | `mybatis.datasource-rw-routing` | 在 xhy-api、xhy-super-admin、xhy-open-api 调用 com.shy..*.service.* 公有方法时，按 @DataSource 注解与方法名前缀自动将当前线程数据库查询路由到主库（WRITE）或只读从库（READ），调用结束或抛异常时清理 ThreadLocal；读接口若命中从库可能存在主从复制延迟。 |
| 100 | `idempotent` | `aop.idempotent` | 执行期间通过 Redis SETNX 实现并发互斥；抢锁失败立即拒绝，方法执行完毕（无论正常返回还是抛出异常）在 finally 中立即删除 Redis 锁键，不做完成后冷却窗口。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `queryOrForm` | `id` | `java.lang.Long` | 是 | - |  |
| `queryOrForm` | `tuId` | `java.lang.Long` | 是 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `userId` | `auth.user` | 是 | `java.lang.Long` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（15 处） |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": "object",
  "properties": {
    "errno": {
      "const": 0
    },
    "errmsg": {
      "const": "成功"
    }
  },
  "required": [
    "errmsg",
    "errno"
  ],
  "additionalProperties": false
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：会员端在线课堂「新增学时」写接口：先按课时 id 查课时并补分类名、浏览统计与用户观看进度，再按报名学员 tuId 校验登录与课时归属，写互动记录后累计会员学时并发事件，学时达标后异步加积分。接口标注 @Idempotent，受请求签名、全局 IP+URI 频控与会员端匿名准入约束。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 调用 onlineClassroomService.getDetail(id,userId)：onlineClassroomMapper.selectByPrimaryKey(id) 查 zp_online_classroom，为空抛 ValidateException「未找到视频信息！」。 | zp_online_classroom | 得到课时详情；课时不存在返回业务码 447 | `xhy-api/src/main/java/com/shy/wx/controller/WxOnlineClassroomController.java#L49-L55`, `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L302-L306` |
| 2 | 仅在 L309 if (onlineClassroom.getCategorySn() != null && onlineClassroom.getCourseId() == 0) 成立时触发 | 调用 infoClient.getByCategorySns(onlineClassroom.getShId(), Collections.singletonList(categorySn), 0, 2) 查询分类并回填 categoryName。 | InfoClient.getByCategorySns, zp_online_classroom | 课时 categoryName 被回填，未命中分类时为 null | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L309-L312` |
| 3 | 仅在 L317 if (userId != null && userId > 0) 成立时触发 | 以入参 courseId 或课时自身 courseId 为进度课程，调用 articleInteractiveMapper.selectByExampleLimitOne 查该用户观看记录，回填 duration 与 hoursAdd。 | zp_article_interactive | 课时详情带当前用户观看进度；匿名调用跳过该查询 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L317-L329`, `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L168` |
| 4 | 无条件（前置校验通过后执行） | 进入 trainingService.addClassHours(tuId,detail,1)：signUpUserMapper.selectByPrimaryKey(tuId) 读 xhy_sign_up_user，查 zp_login 与 xhy_sign_up_info，并 courseMapper.selectByPrimaryKey(courseId) 读课程配置。 | xhy_sign_up_user, zp_training_course | 校验学员/报名状态并解析 shId、memberId 与报名课程 id | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L740-L774`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L61` |
| 5 | 仅在 L775 if (trainingSignUp && course != null) 成立时触发 | 调用 courseContentResolver.resolve(course)（内部 courseMapper.selectByExampleLimitOne 读 zp_training_course）解析内容源课程；课时课程与内容源课程不一致抛「课时不属于当前课程！」。 | zp_training_course | 得到内容源课程 id 供学时归属校验；不一致返回业务码 447 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L775-L781`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L40-L64` |
| 6 | 仅在 L129 if (exist != null) 成立时触发 | 调用 articleInteractiveMapper.updateByPrimaryKeySelective(record) 更新已存在的 zp_article_interactive；记录 hoursAdd 已为 true 时抛「请勿重复添加学时！」。 | zp_article_interactive | 互动记录被更新为 hoursAdd=true；重复上报返回业务码 447 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L131-L136` |
| 7 | 仅在 L129 else !(exist != null) 成立时触发 | 调用 articleInteractiveMapper.insertSelective(record) 插入 zp_article_interactive（type=7、articleId=课时 id、hoursAdd=true、courseId=报名课程）。 | zp_article_interactive | 新增一条课时互动记录 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L139` |
| 8 | 仅在 L796 if (courseId != null && courseId > 0 && Objects.equals(courseId,onlineClassroom.getCourseId())) 成立时触发 | 调用 classHourMapper.attachLegacyOnlineClassHours(shId,userId,courseId,sourceIds) 回填 xhy_member_class_hour 存量行的 course_id。 | xhy_member_class_hour | 存量学时的 course_id 被归位到课时所属课程 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L503`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L796-L799` |
| 9 | 仅在 L793 if (videoHours != null && videoHours > 0) 成立时触发 | 调用 grantFromVideo：redisUtil.tryLock 后 classHourMapper.countBySource 查重、classHourMapper.insertSelective(record) 写 xhy_member_class_hour 并发布 TrainingStudentChangedEvent.classHour。 | xhy_member_class_hour, TrainingStudentChangedEvent.classHour | 新增一条视频学时记录并触发学员统计刷新 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L444`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L476` |
| 10 | 仅在 L817 if (classHours >= totalHours) 成立时触发 | courseMapper.getPartakeHours 汇总已获学时并与 getTotalHoursByCourseId 总学时比较，达标后调用 userPointAutoGrantService.addUserPoint（@Async 异步发放）。 | xhy_member_class_hour, xhy_point | 达到课程总学时则异步发放在线课堂积分，否则跳过 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L812-L820` |
| 11 | 仅在 L104 if (score != 0) 成立时触发 | addUserPoint 内部调用 pointMapper.insertSelective(record) 写 xhy_point 发放积分；score 为 0 时不写库。 | xhy_point | 新增一条在线课堂积分记录 | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L104-L106` |

### 5.2 副作用汇总

- **db_write** `zp_article_interactive`：articleInteractiveMapper.updateByPrimaryKeySelective(record)（exist != null）或 articleInteractiveMapper.insertSelective(record)（exist == null）写课时互动记录（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L136`, `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L139`）
- **db_write** `xhy_member_class_hour`：classHourMapper.attachLegacyOnlineClassHours 回填存量 course_id，classHourMapper.insertSelective(record) 累计视频学时（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L503`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L476`）
- **db_write** `xhy_point`：pointMapper.insertSelective(record) 发放达标积分（`xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L106`）
- **outbound_feign** `InfoClient.getByCategorySns (/info/server/category/getByCategorySns)`：课时 categorySn 非空且 courseId==0 时调用 xhy-info-service 查询分类名（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L310`）
- **transaction** `@Transactional TrainingServiceImpl.addClassHours / MemberClassHourServiceImpl.grantFromVideo`：rollbackFor=Exception.class 事务，异常整笔回滚（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L731`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L430`）
- **event** `TrainingStudentChangedEvent`：grantFromVideo 内发布 TrainingStudentChangedEvent.classHour 事件（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L478`）
- **redis** `grantFromVideo 学时发放锁`：redisUtil.tryLock 抢占锁，完成后 redisUtil.del 释放（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L439`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L485`）

### 5.3 边界条件与异常分支

- 报名学员 tuId 不存在或已删除 → 返回 HTTP 200、业务码 447，提示「未找到学员培训信息！」（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L742`）
- 课时 id 查不到 zp_online_classroom 记录 → 返回 HTTP 200、业务码 447，提示「未找到视频信息！」（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L306`）
- 课时已删除或课时 shId 与报名学员 shId 不一致 → 返回 HTTP 200、业务码 447，提示「未找到有效课时信息！」（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L756`）
- term=1 且按学员 userId 查不到登录记录 → 抛出 AuthorityExpiredException（登录态失效，HTTP 200）（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L760`）
- 课时所属课程与报名课程解析出的内容源课程不一致 → 返回 HTTP 200、业务码 447，提示「课时不属于当前课程！」（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L779`）
- 同一学员对同一课时重复上报学时（已存在记录且 hoursAdd=true） → 返回 HTTP 200、业务码 447，提示「请勿重复添加学时！」（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L131`）
- 缺少必填 query 参数 id 或 tuId，或参数类型转换失败 → 返回 HTTP 200、业务码 443（缺参）或 445（类型错误），由 GlobeExceptionHandler 统一返回（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）

### 5.4 静态不可判定 / 待核实项

- addInteractive 内部存在性查询（branch L124 if openId 非空）源码切片被截断，查重口径未完全展开。
- grantFromVideo 与 UserPointAutoGrantServiceImpl 切片被截断，@Async 异步积分发放时序不可静态判定。
- InfoClient.getByCategorySns 返回内容由 xhy-info-service 决定，本服务无法判定。
- 积分规则与评分配置阈值（xhy_point_rule_new、xhy_global_score_config）由运营配置决定。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_training_course` | 无条件 | `courseMapper.selectByPrimaryKey(courseId)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L774` |
| `read` (SELECT) | `xhy_member_class_hour` | 无条件 | `courseMapper.getPartakeHours(signUpInfo.getShId(),signUpInfo.getSubjectId(),Collections.singletonList(trainingUser.getUserId()))` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L812` / XML `xhy-biz/xhy-biz-training/src/main/resources/com/shy/db/dao/ZpTrainingCourseMapper.xml#L62-75` |
| `read` (SELECT) | `zp_online_classroom` | 无条件 | `onlineClassroomMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L303` |
| `read` (SELECT) | `zp_online_classroom` | 无条件 | `onlineClassroomMapper.selectByPrimaryKeyWithTenant(id,shId)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L304` |
| `read` (SELECT) | `xhy_sign_up_info` | 无条件 | `signUpInfoMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L61` |
| `read` (SELECT) | `zp_online_classroom` | L90 else !(!isLessonInteractive(record.getType())) | `onlineClassroomMapper.selectByPrimaryKey(record.getArticleId())` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L96` |
| `write` (DML) | `zp_article_interactive` | L129 if (exist != null) | `articleInteractiveMapper.updateByPrimaryKeySelective(record)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L136` |
| `write` (DML) | `zp_article_interactive` | L129 else !(exist != null) | `articleInteractiveMapper.insertSelective(record)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L139` |
| `read` (SELECT) | `zp_article_interactive` | 无条件 | `articleInteractiveMapper.selectByPrimaryKey(record.getId())` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L142` |
| `write` (UPDATE) | `xhy_member_class_hour` | L796 if (courseId != null && courseId > 0 && Objects.equals(courseId,onlineClassroom.getCourseId())) | `classHourMapper.attachLegacyOnlineClassHours(shId,userId,courseId,sourceIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L503` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberClassHourMapper.xml#L272-288` |
| `read` (SELECT) | `xhy_member_class_hour` | L793 if (videoHours != null && videoHours > 0) | `classHourMapper.countBySource(shId,userId,SOURCE_TYPE_ONLINE,videoId,courseId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L444` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberClassHourMapper.xml#L258-270` |
| `write` (DML) | `xhy_member_class_hour` | L793 if (videoHours != null && videoHours > 0) | `classHourMapper.insertSelective(record)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L476` |
| `read` (SELECT) | `zp_online_classroom` | 无条件 | `onlineClassroomMapper.getTotalHoursByCourseId(shId,contentCourseId)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L338` / XML `xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/ZpOnlineClassroomMapper.xml#L27-30` |
| `read` (SELECT) | `xhy_point` | L104 if (companyMemberId != null) | `pointMapper.selectCountByExample(example)` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointAutoGrantServiceImpl.java#L111` |
| `read` (SELECT) | `zp_article_interactive` | 无条件 | `articleInteractiveMapper.getArticleInteractiveData(shId,articleId,type)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L258` / XML `xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/ZpArticleInteractiveMapper.xml#L37-50` |
| `read` (SELECT) | `zp_article_interactive` | L317 if (userId != null && userId > 0) | `articleInteractiveMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L168` |
| `read` (SELECT) | `xhy_sign_up_user` | 无条件 | `signUpUserMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L84` |
| `read` (SELECT) | `zp_login` | 无条件 | `loginMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L42` |
| `read` (SELECT) | `zp_training_course` | L775 if (trainingSignUp && course != null) | `courseMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L122` |
| `read` (SELECT) | `zp_article_interactive` | L124 if (StrUtil.isNotBlank(record.getOpenId())) | `articleInteractiveMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L84` |
| `read` (SELECT) | `xhy_member_user` | L448 if (resolvedMemberId == null \|\| resolvedMemberId <= 0) | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L962` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member` | L448 if (resolvedMemberId == null \|\| resolvedMemberId <= 0) | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L962` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_point_rule_new` | L817 if (classHours >= totalHours) | `pointRuleMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L237` |
| `read` (SELECT) | `zp_training_course` | L111 if (record.getCourseId() == null) | `courseMapper.countByContentSourceId(shId,courseId)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L132` / XML `xhy-biz/xhy-biz-training/src/main/resources/com/shy/db/dao/ZpTrainingCourseMapper.xml#L77-83` |
| `read` (SELECT) | `xhy_member` | L448 if (resolvedMemberId == null \|\| resolvedMemberId <= 0) | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131` |
| `read` (SELECT) | `xhy_point_relation` | L35 if (!pointEnum.isDefault()) | `pointRelationMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L583` |
| `read` (SELECT) | `xhy_global_score_config` | L817 if (classHours >= totalHours) | `scoreConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L347` |
| `read` (SELECT) | `xhy_user` | L49 if (member == null) | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `xhy_member` | L51 if (user != null && user.getCompanyId() != null && user.getCompanyId() > 0) | `memberMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L154` |
| `write` (DML) | `xhy_point` | L104 if (score != 0) | `pointMapper.insertSelective(record)` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L106` |
| `read` (SELECT) | `xhy_member_user` | L97 if (memberId == 0) | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member` | L97 if (memberId == 0) | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `zp_expert_info` | L115 if (pointType == PointTypeEnum.EXPERT_POINT.getType()) | `expertInfoMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L90` |
| `read` (SELECT) | `xhy_point_rule_new` | L161 if (record.getRuleId() != null) | `pointRuleMapper.selectByPrimaryKey(record.getRuleId())` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L162` |

**跨服务 Feign 调用**：

| 目标服务 | 方法与路径 | 匹配状态 | 触发分支 | 调用位置 |
| --- | --- | --- | --- | --- |
| `xhy-info-service` | `GET /info/server/category/getByCategorySns` | `MATCHED` | L309 if (onlineClassroom.getCategorySn() != null && onlineClassroom.getCourseId() == 0) | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L310` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L741 if (trainingUser == null \|\| Objects.equals(trainingUser.getDeleted(),1)) | `new ValidateException("未找到学员培训信息！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L742` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L746 if (!Objects.equals(trainingUser.getUserId(),operatorUserId)) | `new ValidateException("无权为其他学员上报学时！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L747` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L749 if (!Objects.equals(trainingUser.getRegistrationStatus(),RegistrationStatusEnum.SUCCESS.getStatus()) && ...) | `new ValidateException("当前报名状态不可累计学时！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L751` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L754 if (onlineClassroom == null \|\| Boolean.TRUE.equals(onlineClassroom.getDeleted()) \|\| !Objects.equals(onli...) | `new ValidateException("未找到有效课时信息！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L756` |
| `com.shy.common.exception.AuthorityExpiredException` | `-` | L759 if (term == 1 && login == null) | `new AuthorityExpiredException()` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L760` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L777 if (onlineClassroom.getCourseId() != null && onlineClassroom.getCourseId() > 0 && !Objects.equals(online...) | `new ValidateException("课时不属于当前课程！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L779` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L305 if (onlineClassroom == null) | `new ValidateException("未找到视频信息！")` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L306` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L775 if (trainingSignUp && course != null) | `AssertUtils.error(course == null,"未找到课程！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L45` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L775 if (trainingSignUp && course != null) | `AssertUtils.error(source.getContentSourceId() != null && source.getContentSourceId() > 0,"被引用的课程不能再引用其他课程")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L61` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L90 else !(!isLessonInteractive(record.getType())) | `AssertUtils.error(record.getArticleId() == null,"课时不存在")` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L95` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L90 else !(!isLessonInteractive(record.getType())) | `AssertUtils.error(lesson == null,"课时不存在")` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L97` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L102 if (record.getCourseId() != null && record.getCourseId() > 0) | `AssertUtils.error(!Objects.equals(contentCourseId,lesson.getCourseId()),"课程与课时不匹配")` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L105` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L130 if (exist.getHoursAdd() && record.getHoursAdd() != null && record.getHoursAdd()) | `new ValidateException("请勿重复添加学时！")` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L131` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L109 if (!ignoreException) | `new ValidateException("添加积分失败")` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L110` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L161 if (record.getRuleId() != null) | `AssertUtils.error(rule == null \|\| !Objects.equals(rule.getShId(),record.getShId()),"规则不存在")` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L164` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L161 if (record.getRuleId() != null) | `AssertUtils.error(ruleTypeEnum == null,"规则不存在")` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L166` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L731`), `@Transactional` (`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L738`), `@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L430`), `@Async` (`xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointAutoGrantServiceImpl.java#L74`), `@DataSource` (`xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointAutoGrantServiceImpl.java#L75`), `@Transactional` (`xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L91`), `@Transactional` (`xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L97`)
- **事件 / Redis / MQ 交互**：`tryLock` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L439`); `publishEvent` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L478`); `del` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L485`); `del` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L491`); `publishEvent` (`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L345`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L637`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L641`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L641`); `delete` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L95`); `delete` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L97`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/55 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxOnlineClassroomController#addClassHours(java.lang.Long,java.lang.Long,java.lang.Long)` → `xhy-api/src/main/java/com/shy/wx/controller/WxOnlineClassroomController.java#L49-L55`
- `[L1 service]` `com.shy.db.service.impl.OnlineClassroomServiceImpl#getDetail(java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L285-L288`
- `[L1 service]` `com.shy.db.service.impl.TrainingServiceImpl#addClassHours(java.lang.Long,com.shy.db.entity.ZpOnlineClassroom,java.lang.Integer)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L730-L735`
- `[L2 service]` `com.shy.db.service.impl.OnlineClassroomServiceImpl#getDetail(java.lang.Long,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L295-L298`
- `[L2 service]` `com.shy.db.service.impl.TrainingServiceImpl#addClassHours(java.lang.Long,java.lang.Long,com.shy.db.entity.ZpOnlineClassroom,java.lang.Integer)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L737-L822`
- `[L3 service]` `com.shy.db.service.impl.OnlineClassroomServiceImpl#getDetail(java.lang.Long,java.lang.Long,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L300-L331`
- `[L3 service]` `com.shy.db.service.impl.SignUpUserServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L144-L147`
- `[L3 service]` `com.shy.db.service.impl.LoginServiceImpl#getByUserId(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginServiceImpl.java#L344-L347`
- `[L3 service]` `com.shy.db.service.impl.SignUpInfoServiceImpl#getSignUpInfoById(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L59-L62`
- `[L3 component]` `com.shy.db.service.support.CourseContentResolver#resolve(com.shy.db.entity.ZpTrainingCourse)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L40-L64`（条件：`L775 if (trainingSignUp && course != null)`）
- `[L3 service]` `com.shy.db.service.impl.ArticleInteractiveServiceImpl#addInteractive(com.shy.db.entity.ZpArticleInteractive)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L87-L143`
- `[L3 service]` `com.shy.db.service.impl.MemberClassHourServiceImpl#attachLegacyOnlineClassHours(java.lang.Integer,java.lang.Long,java.lang.Long,java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L496-L504`（条件：`L796 if (courseId != null && courseId > 0 && Objects.equals(courseId,onlineClassroom.getCourseId()))`）
- `[L3 service]` `com.shy.db.service.impl.MemberClassHourServiceImpl#grantFromVideo(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long,java.lang.String,java.math.BigDecimal,java.lang.Integer,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L429-L494`（条件：`L793 if (videoHours != null && videoHours > 0)`）
- `[L3 service]` `com.shy.db.service.impl.OnlineClassroomServiceImpl#getTotalHoursByCourseId(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L333-L339`
- `[L3 service]` `com.shy.db.service.impl.UserPointAutoGrantServiceImpl#addUserPoint(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long,com.shy.common.enums.UserPointEnum,java.lang.Long)` → `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointAutoGrantServiceImpl.java#L73-L133`（条件：`L817 if (classHours >= totalHours)`）
- `[L4 service]` `com.shy.db.service.impl.ArticleInteractiveServiceImpl#getArticleInteractiveData(java.lang.Integer,java.lang.Long,int)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L256-L259`
- `[L4 service]` `com.shy.db.service.impl.ArticleInteractiveServiceImpl#getInteractiveByUserId(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L153-L169`（条件：`L317 if (userId != null && userId > 0)`）
- `[L4 service]` `com.shy.db.service.impl.SignUpUserBasicServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L82-L85`
- `[L4 component]` `com.shy.db.service.support.LoginQuerySupport#getByUserId(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L33-L43`
- `[L4 component]` `com.shy.db.service.support.CourseContentResolver#getCourse(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L113-L123`（条件：`L775 if (trainingSignUp && course != null)`）
- `[L4 service]` `com.shy.db.service.impl.ArticleInteractiveServiceImpl#isLessonInteractive(java.lang.Integer)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L171-L176`
- `[L4 service]` `com.shy.db.training.spi.CourseContentSourceSpiImpl#resolveContentCourseId(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/training/spi/CourseContentSourceSpiImpl.java#L19-L30`（条件：`L102 if (record.getCourseId() != null && record.getCourseId() > 0)`）
- `[L4 service]` `com.shy.db.training.spi.CourseContentSourceSpiImpl#countReferences(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/training/spi/CourseContentSourceSpiImpl.java#L32-L35`（条件：`L111 if (record.getCourseId() == null)`）
- `[L4 service]` `com.shy.db.service.impl.ArticleInteractiveServiceImpl#getInteractiveByOpenId(java.lang.Integer,java.lang.Long,java.lang.String,java.lang.Integer)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L80-L85`（条件：`L124 if (StrUtil.isNotBlank(record.getOpenId()))`）
