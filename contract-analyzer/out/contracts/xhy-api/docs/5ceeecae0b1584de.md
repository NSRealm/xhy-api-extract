# `GET /mina/wx/exercise/info` — 查询练习信息

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `5ceeecae0b1584de` |
| 声明路径模板 | `/${minaCp.name}/wx/exercise/info` |
| 解析后路径 | `/mina/wx/exercise/info` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxExerciseController#info(java.lang.Integer,java.lang.Long,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxExerciseController.java#L33-L37` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：17） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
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
| 160 | `other` | `meta.api-deprecated` | 仅作弃用版本元数据声明（@Retention(RUNTIME)），当前仓库中没有任何运行时组件消费该注解，不会拒绝调用、不会修改响应头或业务码。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `query` | `shId` | `java.lang.Integer` | 是 | - |  |
| `query` | `exerciseId` | `java.lang.Long` | 是 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `myUserId` | `auth.user` | 是 | `java.lang.Long` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（9 处） |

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
    "data": {}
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

*(当前为静态确定性行为骨架；可通过 `prepare_llm_slices.py` + `wf_narrate_behaviors.py` 补充自然语言条件行为说明)*

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_exercise` | 无条件 | `exerciseMapper.selectByPrimaryKey(exerciseId)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L137` |
| `read` (SELECT) | `xhy_exercise_record` | 无条件 | `recordMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L131` |
| `read` (SELECT) | `xhy_exercise` | L142 if (record == null) | `exerciseMapper.selectByPrimaryKey(exerciseId)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L190` |
| `write` (DML) | `xhy_exercise_record` | L142 if (record == null) | `recordMapper.insertSelective(record)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L207` |
| `read` (SELECT) | `xhy_question_exercise` | 无条件 | `questionExerciseMapper.selectByExample(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L287` |
| `read` (SELECT) | `zp_exam_paper_question` | L368 if (isPaperSource(exercise)) | `examPaperQuestionMapper.selectByExample(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExamPaperServiceImpl.java#L439` |
| `read` (SELECT) | `zp_questionnaire_questions` | 无条件 | `questionsMapper.selectByExample(example)` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2120` |
| `read` (SELECT) | `zp_exam_paper` | L368 if (isPaperSource(exercise)) | `examPaperMapper.selectByPrimaryKey(paperId)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExamPaperServiceImpl.java#L93` |
| `read` (SELECT) | `zp_exam_paper` | L368 if (isPaperSource(exercise)) | `examPaperMapper.selectByExample(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExamPaperServiceImpl.java#L111` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(exercise == null,"未找到练习！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L138` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L142 if (record == null) | `AssertUtils.error(unfinished != null,"有未结束的记录，请先结束后开启新的练习！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L189` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L191 if (!exercise.getOpenOn()) | `new ValidateException("暂不支持练习！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L192` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L195 if (StringUtils.isBlank(exercise.getPaperIds())) | `new ValidateException("请先配置练习试卷！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L196` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L198 if (StringUtils.isBlank(exercise.getQuestionnaireIds())) | `new ValidateException("未配置刷题题库！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L199` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L368 if (isPaperSource(exercise)) | `AssertUtils.error(CollUtil.isEmpty(configured),"请先配置练习试卷！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L338` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L341 if (selected == null \|\| selected <= 0) | `AssertUtils.error(distinctIds.size() != 1,"请选择练习试卷！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L342` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L368 if (isPaperSource(exercise)) | `AssertUtils.error(!distinctIds.contains(selected),"所选试卷不属于本次练习！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L345` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L368 if (isPaperSource(exercise)) | `AssertUtils.error(examPaperService.getById(selected,exercise.getShId()) == null,"试卷不存在或已删除，请联系秘书处！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L346` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |

- **事务/异步/数据源/缓存**：`@DataSource` (`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L135`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxExerciseController#info(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-api/src/main/java/com/shy/wx/controller/WxExerciseController.java#L33-L37`
- `[L1 service]` `com.shy.db.service.impl.ExerciseServiceImpl#info(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L93-L96`
- `[L2 service]` `com.shy.db.service.impl.ExerciseServiceImpl#recordInfo(java.lang.Long,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L134-L159`
- `[L3 service]` `com.shy.db.service.impl.ExerciseServiceImpl#resolveQuestionIds(com.shy.db.entity.XhyExercise,java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L364-L379`
- `[L3 service]` `com.shy.db.service.impl.ExerciseServiceImpl#unfinishRecord(java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L125-L132`
- `[L3 service]` `com.shy.db.service.impl.ExerciseServiceImpl#startExercise(java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L186-L209`（条件：`L142 if (record == null)`）
- `[L3 service]` `com.shy.db.service.impl.ExerciseServiceImpl#getMyExerciseQuestionIds(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L275-L289`
- `[L4 service]` `com.shy.db.service.impl.ExerciseServiceImpl#isPaperSource(com.shy.db.entity.XhyExercise)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L332-L334`
- `[L4 service]` `com.shy.db.service.impl.ExerciseServiceImpl#resolveExercisePaperId(com.shy.db.entity.XhyExercise,java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L336-L348`（条件：`L368 if (isPaperSource(exercise))`）
- `[L4 service]` `com.shy.db.service.impl.ExamPaperServiceImpl#listQuestionIdsInPaperOrder(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExamPaperServiceImpl.java#L424-L452`（条件：`L368 if (isPaperSource(exercise))`）
- `[L4 service]` `com.shy.db.service.impl.QuestionnaireServiceImpl#findQuestionIdByQuestionnaireIds(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2114-L2122`
- `[L4 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`（条件：`L142 if (record == null)`）
- `[L5 service]` `com.shy.db.service.impl.ExerciseServiceImpl#parsePaperIds(java.lang.String)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L321-L326`（条件：`L368 if (isPaperSource(exercise))`）
- `[L5 service]` `com.shy.db.service.impl.ExamPaperServiceImpl#getById(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExamPaperServiceImpl.java#L88-L98`（条件：`L368 if (isPaperSource(exercise))`）
- `[L5 service]` `com.shy.db.service.impl.ExamPaperServiceImpl#getByIds(java.util.List,java.lang.Integer)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExamPaperServiceImpl.java#L100-L114`（条件：`L368 if (isPaperSource(exercise))`）
- `[L5 other]` `com.shy.common.util.SequenceUtils#getNowTime()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171`（条件：`L142 if (record == null)`）
- `[L5 other]` `com.shy.common.util.SequenceUtils#getNextMill()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167`（条件：`L110 if (sequence == 0L)`）
