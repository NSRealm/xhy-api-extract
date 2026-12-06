# `GET /mina/training/courseList` — 获取课程列表

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `e0a49addff2477ae` |
| 声明路径模板 | `/${minaCp.name}/training/courseList` |
| 解析后路径 | `/mina/training/courseList` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxTrainingCourseController#courseList(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxTrainingCourseController.java#L39-L46` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：7） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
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
| `query` | `page` | `java.lang.Integer` | 是 | - |  |
| `query` | `size` | `java.lang.Integer` | 是 | - |  |
| `query` | `tagId` | `java.lang.Integer` | 否 | - |  |
| `query` | `title` | `java.lang.String` | 否 | - |  |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：会员端培训课程列表查询（GET /mina/training/courseList），经 /mina/** 匿名准入、Bearer 令牌/内网直连免登、请求签名校验与全局 IP+URI 频控。必填 shId/page/size，按 shId、上线状态、截止时间、标题与分类标签过滤 zp_training_course 并分页排序；userId!=0 时额外读取报名记录回填 payed/expireTime，接口无写库与跨服务调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 控制器绑定必填 shId/page/size、可选 tagId/title 与 @RequestUser(false) userId，调用 trainingService.getCourseListByUser | shId, page, size | 进入课程列表查询流程 | `xhy-api/src/main/java/com/shy/wx/controller/WxTrainingCourseController.java#L39-L46` |
| 2 | 仅在 L206 if (tagId != null && tagId > 0) 成立时触发 | resolveTagIdsForFilter → classificationService.getTagByIds → classificationMapper.selectByExample 读取 xhy_classification 解析筛选标签 id | xhy_classification, tagId | 得到用于 FIND_IN_SET 匹配的 tagId 集合 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L368`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L207` |
| 3 | 仅在 L1190 if (tag.getParentId() != null && tag.getParentId() == 0) 成立时触发 | classificationService.getListByType → classificationMapper.selectByExample 读取该 shId 培训类型全部分类，展开一级分类下的二级 tagId | xhy_classification | 一级分类时把自身与全部子级 tagId 一起参与过滤 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L59` |
| 4 | 无条件（前置校验通过后执行） | PageHelper.startPage(page,size) 后 courseMapper.selectByExample(example) 查询 zp_training_course（shId、isPackage=0、deleted=0、上线且未截止、title 模糊、sort_order 排序），列表置空 description | zp_training_course | 得到当前页课程列表（可能为空） | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L958-L959`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L217` |
| 5 | 无条件（前置校验通过后执行） | 课程列表为空时直接 return new HashMap<>(0)，不查询报名记录也不组装 total/list | getCourseListByUser | HTTP 200、业务码 0，data 为空对象（无 total/list 键） | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L960-L962` |
| 6 | 仅在 L963 if (userId != 0) 成立时触发 | trainingSignUserService.getRecordsByUserIdAndSubjectIds(userId,courseIds,2) → trainingSignUpMapper 的 XML 查询读取 xhy_sign_up_user、xhy_sign_up_info，回填 payed/expireTime | xhy_sign_up_user, xhy_sign_up_info | 登录用户课程列表带上报名状态与到期时间 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingSignUserServiceImpl.java#L40` |
| 7 | 无条件（前置校验通过后执行） | 组装 total=PageInfo.of(courses).getTotal()、list=courses 的 Map，由控制器 ResponseUtil.ok 返回 | PageInfo, ResponseUtil.ok | HTTP 200、业务码 0，data 含 total 与 list | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L973-L976`, `xhy-api/src/main/java/com/shy/wx/controller/WxTrainingCourseController.java#L43-L45` |

### 5.3 边界条件与异常分支

- 缺少必填参数 shId/page/size → 返回 HTTP 200、业务码 443（缺少必填请求参数）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- shId/page/size/tagId 参数类型转换失败 → 返回 HTTP 200、业务码 445（参数类型转换失败）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- 过滤后课程列表为空 → 返回 HTTP 200、业务码 0，data 为空 HashMap（不含 total/list 键）（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L960-L962`）
- userId 为 0 或未登录 → 跳过报名记录查询，返回的课程不带 payed/expireTime 值（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L963-L971`）
- tagId 等于 -1 → 仅匹配无分类课程（条件 tag_id is null or tag_id = 0），返回 HTTP 200、业务码 0（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L203-L205`）
- tagId>0 但在 xhy_classification 中查不到该标签 → 退化为按原始 tagId 单值做过滤，不抛异常（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L1185-L1187`）
- @RequestUser 上下文注入缺失（未携带有效登录态） → 返回 HTTP 200、业务码 426（上下文注入缺失）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）

### 5.4 静态不可判定 / 待核实项

- TrainingSignUpMapper.xml#L88-104 的 foreach 动态条件、租户与状态过滤细节未在切片展示。
- PageHelper 分页对 total 的统计口径依赖 PageInfo，切片未展示空列表以外场景。
- isWxApp=true 时 endTime 为空或大于等于当前时间的过滤与上线判断的交互细节未展示。
- title 模糊查询与 tagId FIND_IN_SET 条件的 SQL 拼接结果未展示。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_training_course` | 无条件 | `courseMapper.selectByExample(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L217` |
| `read` (SELECT) | `xhy_sign_up_user` | L963 if (userId != 0) | `trainingSignUpMapper.getRecordsByUserIdAndSubjectIds(userId,subjectIds,type)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingSignUserServiceImpl.java#L40` / XML `xhy-biz/xhy-biz-training/src/main/resources/com/shy/db/dao/TrainingSignUpMapper.xml#L88-104` |
| `read` (SELECT) | `xhy_sign_up_info` | L963 if (userId != 0) | `trainingSignUpMapper.getRecordsByUserIdAndSubjectIds(userId,subjectIds,type)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingSignUserServiceImpl.java#L40` / XML `xhy-biz/xhy-biz-training/src/main/resources/com/shy/db/dao/TrainingSignUpMapper.xml#L88-104` |
| `read` (SELECT) | `xhy_classification` | L206 if (tagId != null && tagId > 0) | `classificationMapper.selectByExample(example)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L368` |
| `read` (SELECT) | `xhy_classification` | L1190 if (tag.getParentId() != null && tag.getParentId() == 0) | `classificationMapper.selectByExample(example)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L59` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxTrainingCourseController#courseList(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-api/src/main/java/com/shy/wx/controller/WxTrainingCourseController.java#L39-L46`
- `[L1 service]` `com.shy.db.service.impl.TrainingServiceImpl#getCourseListByUser(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L956-L977`
- `[L2 service]` `com.shy.db.service.impl.TrainingServiceImpl#getTrainingCoursesByShId(java.lang.Integer,java.lang.Boolean,java.lang.String,java.lang.Boolean,java.lang.Integer)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L182-L221`
- `[L2 service]` `com.shy.db.service.impl.TrainingSignUserServiceImpl#getRecordsByUserIdAndSubjectIds(java.lang.Long,java.util.List,int)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingSignUserServiceImpl.java#L38-L43`（条件：`L963 if (userId != 0)`）
- `[L3 service]` `com.shy.db.service.impl.TrainingServiceImpl#resolveTagIdsForFilter(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L1181-L1204`（条件：`L206 if (tagId != null && tagId > 0)`）
- `[L4 service]` `com.shy.db.service.impl.ClassificationServiceImpl#getTagByIds(java.util.List)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L361-L369`（条件：`L206 if (tagId != null && tagId > 0)`）
- `[L4 service]` `com.shy.db.service.impl.ClassificationServiceImpl#getListByType(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Boolean,java.lang.String,java.lang.String)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L43-L60`（条件：`L1190 if (tag.getParentId() != null && tag.getParentId() == 0)`）
