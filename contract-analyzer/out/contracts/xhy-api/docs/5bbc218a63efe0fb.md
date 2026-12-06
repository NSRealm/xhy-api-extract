# `GET /mms/onlineClassroom/list` — list

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `5bbc218a63efe0fb` |
| 声明路径模板 | `/mms/onlineClassroom/list` |
| 解析后路径 | `/mms/onlineClassroom/list` |
| 访问边界 | 普通 Bearer 令牌（Redis 会话） |
| 处理方法 | `com.shy.mms.controller.MmsTrainingController#list(java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Long,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/mms/controller/MmsTrainingController.java#L99-L105` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：8） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 80 | `paramInjection` | `param.request-user` | 服务端从登录会话自动向标注 @RequestUser 的 Long 形参注入当前用户 userId（调用方无需也不能通过请求参数伪造）；value=true 时要求已登录且已绑定用户，value=false 时游客默认注入 0L。 |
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
| `query` | `shId` | `java.lang.Integer` | 是 | - |  |
| `query` | `page` | `java.lang.Integer` | 否 | `1` |  |
| `query` | `courseId` | `java.lang.Long` | 否 | `0` |  |
| `query` | `type` | `java.lang.Integer` | 否 | - |  |
| `query` | `size` | `java.lang.Integer` | 否 | `10` |  |
| `query` | `categorySn` | `java.lang.Integer` | 否 | - |  |
| `query` | `title` | `java.lang.String` | 否 | - |  |
| `query` | `sectionId` | `java.lang.Long` | 否 | - |  |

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
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（2 处） |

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
    },
    "data": {
      "type": "object",
      "additionalProperties": true
    }
  },
  "required": [
    "data",
    "errmsg",
    "errno"
  ],
  "additionalProperties": false
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：小程序在线课堂列表查询接口（GET /mms/onlineClassroom/list），需 Bearer 令牌认证并叠加请求签名校验，开发环境内网直连可由 InnerAccessAuthFilter 免登注入租户；@RequestUser 注入当前登录用户 ID。流程按 shId/courseId/分类/标题构建 ZPExample 分页查询 zp_online_classroom，再按 courseId 与 userId 分支远程调用 xhy-info-service 补分类名、读 zp_article_interactive 补浏览数与观看进度，最后返回 list/total；接口不写库。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 接收 GET 请求，@RequestParam 绑定 shId/page/courseId/type/size/categorySn/title/sectionId，@RequestUser 注入 userId，调用 onlineClassroomService.getList | MmsTrainingController.list, onlineClassroomService.getList | 进入业务逻辑；参数缺失或类型错误分别由全局异常处理返回 443/445 | `xhy-api/src/main/java/com/shy/mms/controller/MmsTrainingController.java#L99-L105`, `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95` |
| 2 | 仅在 L108 if (queryCourseId != null && queryCourseId > 0) 时触发 | resolveContentCourseId 解析内容源课程：courseMapper.selectByExampleLimitOne 按 shId+id+deleted 查 zp_training_course，并校验只允许一级引用 | zp_training_course, courseMapper.selectByExampleLimitOne | 得到实际查询用课程 id；源课程不存在或失效时回退原 id | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L122`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/training/spi/CourseContentSourceSpiImpl.java#L19-L30` |
| 3 | 仅在 L116 if (categorySn != null) 时触发 | infoClient.getLeaveList 取分类下级（为空时仅用 categorySn），再 infoClient.getByCategorySn 判定 isList 决定排序，并 andIn categorySn 过滤 | InfoClient.getLeaveList (/info/server/category/getLeaveList), InfoClient.getByCategorySn (/info/server/category/getByCategorySn) | 得到分类过滤列表与 isLeave 排序规则 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L117-L126` |
| 4 | 无条件（前置校验通过后执行） | 构建 ZPExample（shId/courseId/deleted=0 及可选 sectionId/title/type/publishStatus），PageHelper.startPage 后 onlineClassroomMapper.selectByExample 查 zp_online_classroom | zp_online_classroom, onlineClassroomMapper.selectByExample | 返回按 sort_order、publish_time desc 排序的课堂分页列表 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L152` |
| 5 | 若课堂列表为空（onlineClassrooms.isEmpty()） | getList 在列表为空时直接返回空 map，不再执行后续分类名与互动数据补全 | Map<String,Object> | 返回 HTTP 200、业务码 0，data 为空对象 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L70-L72` |
| 6 | 仅在 L74 if (courseId == 0L) 时触发 | infoClient.getByCategorySns 批量查分类名，逐个回填 onlineClassrooms 的 categoryName | InfoClient.getByCategorySns (/info/server/category/getByCategorySns) | 分类名补全；分类缺失时用空 CategoryBo 兜底 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L76-L77` |
| 7 | 仅在 L81 if (userId == 0) 时触发 | articleInteractiveService.getDataByTypeAndArticleIds 经 articleInteractiveMapper.getArticleInteractiveDataByTypeAndIds 与 getArticleInteractiveDifDataByTypeAndIds 读 zp_article_interactive，回填 views | zp_article_interactive, articleInteractiveMapper.getArticleInteractiveDataByTypeAndIds, articleInteractiveMapper.getArticleInteractiveDifDataByTypeAndIds | 游客视角浏览数补全（展示值减去虚构值） | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L264`, `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L266` |
| 8 | 仅在 L86 if (userId > 0) 时触发 | articleInteractiveService.getByArticleIdsAndUserId 经 articleInteractiveMapper.selectByExample 按 shId/userId/articleId/type/courseId 读 zp_article_interactive，回填 duration、hoursAdd | zp_article_interactive, articleInteractiveMapper.selectByExample | 登录用户观看进度与已观看时长补全 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L335` |
| 9 | 无条件（前置校验通过后执行） | 把课堂列表与 PageInfo 统计的 total 装入 map，控制器 ResponseUtil.ok(map) 返回 | list, total | 返回 HTTP 200、业务码 0，data 含 list 与 total | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L97-L99`, `xhy-api/src/main/java/com/shy/mms/controller/MmsTrainingController.java#L104` |

### 5.2 副作用汇总

- **outbound_feign** `InfoClient.getByCategorySns (/info/server/category/getByCategorySns)`：仅在 L74 if (courseId == 0L) 时触发，向 xhy-info-service 批量查询分类名用于回填列表（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L76`）
- **outbound_feign** `InfoClient.getLeaveList (/info/server/category/getLeaveList)`：仅在 L116 if (categorySn != null) 时触发，向 xhy-info-service 查询分类下级列表（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L117`）
- **outbound_feign** `InfoClient.getByCategorySn (/info/server/category/getByCategorySn)`：仅在 L116 if (categorySn != null) 时触发，向 xhy-info-service 查询分类详情以判定 isList 排版（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L119`）

### 5.3 边界条件与异常分支

- 缺少必填 query 参数 shId → 返回 HTTP 200、业务码 443，提示缺少必填请求参数（MissingServletRequestParameterException）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- page/size/courseId/type 等参数类型转换失败 → 返回 HTTP 200、业务码 445（MethodArgumentTypeMismatchException）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- 仅在 L108 if (queryCourseId != null && queryCourseId > 0) 时触发：内容源课程解析命中 AssertUtils.error(course == null,"未找到课程！") → 返回 HTTP 200、业务码 447，提示未找到课程（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L45`）
- 仅在 L108 if (queryCourseId != null && queryCourseId > 0) 时触发：源课程自身仍引用其他课程 → 返回 HTTP 200、业务码 447，提示被引用的课程不能再引用其他课程（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L61`）
- @RequestUser 上下文注入缺失（未登录或无用户身份） → 返回 HTTP 200、业务码 426（NoAuthorityException 由全局异常处理）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）

### 5.4 静态不可判定 / 待核实项

- Feign 依赖 xhy-info-service 的 getByCategorySns/getLeaveList/getByCategorySn 返回结构未在本接口证据中展开。
- ZPExample 条件拼接与 PageHelper 分页生成的最终 SQL 依赖运行时参数，未静态展开。
- courseId>0 时 CourseContentResolver.resolve 内 447 断言在当前读链路的实际可达性未完全证实。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_online_classroom` | 无条件 | `onlineClassroomMapper.selectByExample(example)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L152` |
| `read` (SELECT) | `zp_article_interactive` | L81 if (userId == 0) | `articleInteractiveMapper.getArticleInteractiveDataByTypeAndIds(shId,ids,type)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L264` / XML `xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/ZpArticleInteractiveMapper.xml#L51-69` |
| `read` (SELECT) | `zp_article_interactive` | L81 if (userId == 0) | `articleInteractiveMapper.getArticleInteractiveDifDataByTypeAndIds(shId,ids,type)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L266` / XML `xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/ZpArticleInteractiveMapper.xml#L70-87` |
| `read` (SELECT) | `zp_article_interactive` | L86 if (userId > 0) | `articleInteractiveMapper.selectByExample(example)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L335` |
| `read` (SELECT) | `zp_training_course` | L108 if (queryCourseId != null && queryCourseId > 0) | `courseMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L122` |

**跨服务 Feign 调用**：

| 目标服务 | 方法与路径 | 匹配状态 | 触发分支 | 调用位置 |
| --- | --- | --- | --- | --- |
| `xhy-info-service` | `GET /info/server/category/getByCategorySns` | `MATCHED` | L74 if (courseId == 0L) | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L76` |
| `xhy-info-service` | `GET /info/server/category/getLeaveList` | `MATCHED` | L116 if (categorySn != null) | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L117` |
| `xhy-info-service` | `GET /info/server/category/getByCategorySn` | `MATCHED` | L116 if (categorySn != null) | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L119` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L108 if (queryCourseId != null && queryCourseId > 0) | `AssertUtils.error(course == null,"未找到课程！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L45` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L108 if (queryCourseId != null && queryCourseId > 0) | `AssertUtils.error(source.getContentSourceId() != null && source.getContentSourceId() > 0,"被引用的课程不能再引用其他课程")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L61` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.mms.controller.MmsTrainingController#list(java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Long,java.lang.Long)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsTrainingController.java#L99-L105`
- `[L1 service]` `com.shy.db.service.impl.OnlineClassroomServiceImpl#getList(java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L62-L100`
- `[L2 service]` `com.shy.db.service.impl.OnlineClassroomServiceImpl#getOnlineClassrooms(java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.String,java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L102-L153`
- `[L2 service]` `com.shy.db.service.impl.ArticleInteractiveServiceImpl#getDataByTypeAndArticleIds(java.lang.Integer,int,java.util.List)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L261-L280`（条件：`L81 if (userId == 0)`）
- `[L2 service]` `com.shy.db.service.impl.ArticleInteractiveServiceImpl#getByArticleIdsAndUserId(java.util.List,java.lang.Long,java.lang.Integer,int,java.lang.Long)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L325-L336`（条件：`L86 if (userId > 0)`）
- `[L3 service]` `com.shy.db.training.spi.CourseContentSourceSpiImpl#resolveContentCourseId(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/training/spi/CourseContentSourceSpiImpl.java#L19-L30`（条件：`L108 if (queryCourseId != null && queryCourseId > 0)`）
- `[L4 component]` `com.shy.db.service.support.CourseContentResolver#getCourse(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L113-L123`（条件：`L108 if (queryCourseId != null && queryCourseId > 0)`）
- `[L4 component]` `com.shy.db.service.support.CourseContentResolver#resolve(com.shy.db.entity.ZpTrainingCourse)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L40-L64`（条件：`L108 if (queryCourseId != null && queryCourseId > 0)`）
