# `POST /admin/training/updateSection` — 编辑章节

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `4e9efcaea735ad06` |
| 声明路径模板 | `/admin/training/updateSection` |
| 解析后路径 | `/admin/training/updateSection` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminTrainingCourseController#updateSection(com.shy.db.entity.XhyTrainingSection,com.shy.common.auth.entity.XhyPrincipal)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminTrainingCourseController.java#L87-L93` |
| 行为复杂度 | `BRANCHED`（调用闭包方法数：5） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 80 | `paramInjection` | `param.login-info` | 服务端向标注 @LoginInfo 的 XhyPrincipal 形参注入完整登录主体（含 id、shId、username、mobile、adminBranch、isAdmin、userId、memberId、offerId、companyId、isMember、principalType[1=ADMIN/2=USER/3=LOGIN/5=COMPANY]），调用方无需传参；正常非白名单接口未登录由安全链拦 401。 |
| 80 | `bodyRewrite` | `tenant.body-sh-id-rewrite` | 在 com.shy.admin.controller 与 com.shy.minaAdmin.controller 下，对实现 TenantShIdBody 的非空 @RequestBody 对象（未标 @KeepBodyShId），于参数校验前强制调用 setShId(AuthContext.current().requireShId()) 用当前登录租户覆盖请求体中的 shId；调用方传入的 shId 将被忽略，无租户登录态（含平台/超管身份 shId<=0/null）直接返回 426。 改写字段: `shId` |
| 90 | `other` | `aop.log-info-init` | 在匹配控制器方法执行前将客户端 IP（IpUtil.getClientIp()）写入 SLF4J MDC 的 ip 键，方法结束（含异常）后清空整个线程 MDC；不拦截请求，不修改请求或响应。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 95 | `other` | `mybatis.datasource-rw-routing` | 在 xhy-api、xhy-super-admin、xhy-open-api 调用 com.shy..*.service.* 公有方法时，按 @DataSource 注解与方法名前缀自动将当前线程数据库查询路由到主库（WRITE）或只读从库（READ），调用结束或抛异常时清理 ThreadLocal；读接口若命中从库可能存在主从复制延迟。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `body` | `section` | `com.shy.db.entity.XhyTrainingSection` | 是 | - |  |

#### 请求对象展开：`section` (`com.shy.db.entity.XhyTrainingSection`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `id` | `java.lang.Long` | 否 | - |  |
| `shId` | `java.lang.Integer` | 否 | - |  |
| `title` | `java.lang.String` | 否 | - | 章节标题 |
| `thumbImg` | `java.lang.String` | 否 | - | 章节配图 |
| `courseId` | `java.lang.Long` | 否 | - | 培训id |
| `sortOrder` | `java.lang.Short` | 否 | - |  |
| `createTime` | `java.util.Date` | 否 | - |  |
| `updateTime` | `java.util.Date` | 否 | - |  |
| `deleted` | `java.lang.Boolean` | 否 | - |  |
| `description` | `java.lang.String` | 否 | - | 章节简介 |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `principal` | `auth.loginInfo` | 是 | `com.shy.common.auth.entity.XhyPrincipal` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（7 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端编辑培训章节接口：POST /admin/training/updateSection，请求体 XhyTrainingSection，按 @LoginInfo 注入的登录协会校验章节归属后 selective 更新 xhy_training_section。接口受 admin_required 鉴权、Bearer 会话、请求签名防重放与请求体缓存等横切规则约束；课程变更时解析内容源课程并校验目标课程属登录协会，shId 一律强制置空不可由请求体修改。全程无 Feign、事务、事件等其它副作用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 前置校验通过后执行：admin 主体鉴权、Bearer 会话、请求签名防重放与 @LoginInfo 主体注入均已完成 | updateSection(@RequestBody XhyTrainingSection section, @LoginInfo XhyPrincipal principal) 接收章节实体与登录主体，调用 trainingService.updateSection(principal.getShId(), section) | AdminTrainingCourseController.updateSection, XhyTrainingSection | 主体注入缺失返回 HTTP 200 业务码 426；进入 Service 后按后续校验结果处理 | `xhy-api/src/main/java/com/shy/admin/controller/AdminTrainingCourseController.java#L87-L93`, `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95` |
| 2 | 前置校验通过后执行：请求体已绑定 | updateSection(shId, section) 先断言 section 非空且 section.getId() 非空，参数错误直接中断 | section.id | section 或 id 为空时返回 HTTP 200 业务码 447「参数错误」 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L1405-L1407` |
| 3 | 前置校验通过后执行：入参已通过校验 | sectionMapper.selectByPrimaryKey(section.getId()) 读取 xhy_training_section 原记录，并断言存在且 exist.getShId() 等于登录 shId | xhy_training_section, sectionMapper.selectByPrimaryKey | 章节不存在或不属于当前协会时返回 HTTP 200 业务码 447「未找到章节！」 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L1408-L1410` |
| 4 | 仅在 L1411 if (section.getCourseId() != null && !Objects.equals(section.getCourseId(),exist.getCourseId())) 成立时触发 | courseContentResolver.getContentCourse(shId, courseId)：getCourse 按 shId+id+deleted=false 用 courseMapper.selectByExampleLimitOne 读 zp_training_course，再 resolve 校验一级引用，最后 section.setCourseId(内容课程id) | zp_training_course, CourseContentResolver.getContentCourse | 课程参数缺失返回 447「请选择课程」、课程不存在/跨协会返回 447「未找到课程！」、内容源课程不存在返回 447「内容源课程不存在！」 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L1411-L1414`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L100-L111` |
| 5 | 前置校验通过后执行：章节归属已校验 | 课程未变更时 section.setCourseId(null) 使 selective 跳过改挂课程；无论是否变更均 section.setShId(null)，禁止请求体改租户 | section.courseId, section.shId | 请求体中的课程归属与租户字段不会覆盖库中原值 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L1415-L1420` |
| 6 | 前置校验通过后执行：courseId/shId 已按归属规则处理完毕 | sectionMapper.updateByPrimaryKeySelective(section) 仅按非空字段更新 xhy_training_section，成功后 ResponseUtil.ok() 返回 | xhy_training_section, sectionMapper.updateByPrimaryKeySelective | 返回 HTTP 200 业务码 0，无 data | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L1420-L1421`, `xhy-api/src/main/java/com/shy/admin/controller/AdminTrainingCourseController.java#L92` |

### 5.2 副作用汇总

- **db_write** `xhy_training_section`：sectionMapper.updateByPrimaryKeySelective(section) 按非空字段更新章节；courseId 仅在课程变更分支回填为内容课程 id，shId 恒为 null 不更新（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L1421`）

### 5.3 边界条件与异常分支

- 请求体 section 为空或缺少 section.id → 返回 HTTP 200、业务码 447，提示「参数错误」（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L1407`）
- 章节不存在或不属于当前登录协会 → 返回 HTTP 200、业务码 447，提示「未找到章节！」（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L1410`）
- 课程变更分支中 shId 为空、courseId 为空或<=0 → 返回 HTTP 200、业务码 447，提示「请选择课程」（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L101`）
- 目标课程不存在、已删除或不属于当前协会 → 返回 HTTP 200、业务码 447，提示「未找到课程！」（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L103`）
- 解析到内容源课程 id 后回查内容源课程为空 → 返回 HTTP 200、业务码 447，提示「内容源课程不存在！」（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L109`）
- 被引用的内容源课程自身又引用了其他课程（非一级引用） → 返回 HTTP 200、业务码 447，提示「被引用的课程不能再引用其他课程」（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L61`）
- 登录主体或上下文注入缺失（@LoginInfo 解析失败） → 返回 HTTP 200、业务码 426（NoAuthorityException 由 GlobeExceptionHandler 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）

### 5.4 静态不可判定 / 待核实项

- updateByPrimaryKeySelective 实际更新列由 MyBatis 生成器按实体非空字段决定，digest 未展开字段级规则。
- 章节排序、课时关联等字段是否由实体校验或数据库约束保证，切片未展示。
- 请求体缓存过滤器与签名拦截器对 body 的读取顺序未展开，实际影响无法静态确认。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_training_section` | 无条件 | `sectionMapper.selectByPrimaryKey(section.getId())` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L1408` |
| `write` (DML) | `xhy_training_section` | 无条件 | `sectionMapper.updateByPrimaryKeySelective(section)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L1421` |
| `read` (SELECT) | `zp_training_course` | L1411 if (section.getCourseId() != null && !Objects.equals(section.getCourseId(),exist.getCourseId())) | `courseMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L122` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(section == null \|\| section.getId() == null,"参数错误")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L1407` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(exist == null \|\| !Objects.equals(exist.getShId(),shId),"未找到章节！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L1410` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1411 if (section.getCourseId() != null && !Objects.equals(section.getCourseId(),exist.getCourseId())) | `AssertUtils.error(shId == null \|\| courseId == null \|\| courseId <= 0,"请选择课程")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L101` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1411 if (section.getCourseId() != null && !Objects.equals(section.getCourseId(),exist.getCourseId())) | `AssertUtils.error(course == null,"未找到课程！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1411 if (section.getCourseId() != null && !Objects.equals(section.getCourseId(),exist.getCourseId())) | `AssertUtils.error(contentCourse == null,"内容源课程不存在！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L109` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1411 if (section.getCourseId() != null && !Objects.equals(section.getCourseId(),exist.getCourseId())) | `AssertUtils.error(course == null,"未找到课程！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L45` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1411 if (section.getCourseId() != null && !Objects.equals(section.getCourseId(),exist.getCourseId())) | `AssertUtils.error(source.getContentSourceId() != null && source.getContentSourceId() > 0,"被引用的课程不能再引用其他课程")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L61` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminTrainingCourseController#updateSection(com.shy.db.entity.XhyTrainingSection,com.shy.common.auth.entity.XhyPrincipal)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminTrainingCourseController.java#L87-L93`
- `[L1 service]` `com.shy.db.service.impl.TrainingServiceImpl#updateSection(java.lang.Integer,com.shy.db.entity.XhyTrainingSection)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L1405-L1422`
- `[L2 component]` `com.shy.db.service.support.CourseContentResolver#getContentCourse(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L95-L111`（条件：`L1411 if (section.getCourseId() != null && !Objects.equals(section.getCourseId(),exist.getCourseId()))`）
- `[L3 component]` `com.shy.db.service.support.CourseContentResolver#getCourse(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L113-L123`（条件：`L1411 if (section.getCourseId() != null && !Objects.equals(section.getCourseId(),exist.getCourseId()))`）
- `[L3 component]` `com.shy.db.service.support.CourseContentResolver#resolve(com.shy.db.entity.ZpTrainingCourse)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L40-L64`（条件：`L1411 if (section.getCourseId() != null && !Objects.equals(section.getCourseId(),exist.getCourseId()))`）
